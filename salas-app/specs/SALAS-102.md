# SALAS-102 — Cancelación de reservas desde la página de sala y la API

## Contexto
Actualmente no existe ningún mecanismo en la aplicación ni en la API para cancelar una reserva; Recepción debe borrar líneas manualmente en `data/reservations.csv`, perdiendo la trazabilidad de quién canceló qué. Se necesita permitir que cada usuario cancele sus propias reservas futuras tanto desde la vista web de detalle de la sala (`/sala?id=X`) como desde la API REST para integrarlo con el bot de la intranet.

## Decisiones de diseño y justificación
1. **Identificación del titular sin sistema de login:** La aplicación carece de sesiones y contraseñas. Para cancelar, el usuario debe proporcionar su `email`, que se compara sin distinguir mayúsculas/minúsculas (`equalsIgnoreCase`) con el `email` guardado en la reserva. *Limitación asumida:* no se implementa autenticación ni gestión de sesiones (fuera de alcance); el email actúa como confirmación de titularidad en una intranet de confianza para evitar cancelaciones accidentales de reservas ajenas.
2. **Conservación del histórico mediante estado en CSV:** En lugar de eliminar la fila de `reservations.csv`, se añade una octava columna `estado` con valores `ACTIVA` o `CANCELADA`.
   - **Compatibilidad hacia atrás:** Las filas existentes de 7 columnas (sin columna `estado`, como en `data/reservations.csv` y `Fixtures`) se leen automáticamente con estado `ACTIVA` sin exigir migrar los ficheros previos.
   - **Efecto sobre disponibilidad:** Las reservas con estado `CANCELADA` no bloquean la sala en `SalaService.buscarDisponibles`, no generan conflicto al crear nuevas reservas en `ReservaService` y no cuentan en `reservasHoy` de `HomeController`.
   - **Visibilidad del histórico:** La tabla de reservas en `/sala?id=X` y `GET /api/reservas?salaId=X` sigue listando tanto reservas activas como canceladas indicando su estado (`ACTIVA` / `CANCELADA`), mostrando la acción de cancelar únicamente en las reservas `ACTIVA`.
3. **Regla temporal ("ya ha pasado o ya ha empezado"):** Una reserva solo puede cancelarse si su instante de inicio (`fecha` + `horaInicio`) es estrictamente posterior (`isAfter`) al instante actual (`LocalDateTime.now()`). Si `inicio <= ahora`, la cancelación se rechaza. Para permitir pruebas deterministas sin depender del reloj del sistema, `ReservaService` obtendrá la fecha/hora actual a través de un método protegido o inyectable (`ahora()`).

## Objetivo y contratos de integración
### 1. Modelo y persistencia (`Reserva`, `CsvReservaRepository`)
- Añadir el atributo privado `estado` (`String`, valor por defecto `"ACTIVA"`) con getter/setter en `Reserva`.
- Actualizar `CsvReservaRepository` para leer las 8 columnas (`id;salaId;fecha;horaInicio;horaFin;email;motivo;estado`, asumiendo `"ACTIVA"` si falta la octava columna) y escribir siempre las 8 columnas al persistir cambios, además de ofrecer un método `actualizar(Reserva)` (o `guardar`) que reescriba el CSV conservando el resto de registros.

### 2. Lógica de negocio (`ReservaService`)
- Exponer un método de cancelación (por ejemplo `cancelar(int reservaId, String email)`) que valide en orden:
  1. `reservaId` válido y existente en el repositorio.
  2. Estado actual de la reserva igual a `"ACTIVA"` (si ya está `"CANCELADA"`, rechazar).
  3. `email` no nulo/vacío y coincidente con `reserva.getEmail()` ignorando mayúsculas/minúsculas.
  4. Inicio de la reserva (`fecha` + `horaInicio`) estrictamente posterior a `ahora()`.
- Si todas las comprobaciones pasan, cambiar el estado de la reserva a `"CANCELADA"` y persistir en CSV.

### 3. Interfaz Web (`SalasController`, `ReservaController`, `sala.html`, `Main`)
- Añadir el placeholder `{{error}}` en `templates/sala.html` encima de la tabla de reservas (usando `<div class='error'>...</div>` cuando haya error, o `""` si no lo hay).
- En la tabla de reservas de `/sala?id=<id>` (`SalasController.detalle`), añadir columnas de `Estado` y `Acción`. Para reservas `ACTIVA`, incluir un formulario `<form method="post" action="/cancelar">` con campos ocultos `reservaId` y `salaId`, un campo `<input type="text" name="email" placeholder="Tu email">` y un botón `Cancelar`. Para reservas `CANCELADA`, mostrar el texto `Cancelada` sin formulario.
- Registrar `POST /cancelar` en `Main.java` (atendido por `ReservaController`):
  - Si la cancelación tiene éxito, redirigir con HTTP `303` (`Http.redirect`) a `/sala?id=<salaId>`.
  - Si falla, volver a renderizar `sala.html` de esa sala mostrando el mensaje de error en `{{error}}` (con código HTTP `200`).

### 4. API REST (`ApiController`, `Main`)
- Registrar `POST /api/reservas/cancelar` en `Main.java` (atendido por `ApiController`).
- Recibir `reservaId` y `email` como parámetros `application/x-www-form-urlencoded` (`Http.parseForm`).
- Responder siempre con `Content-Type: application/json; charset=utf-8` y HTTP `200`:
  - Éxito: `{"ok":true}`
  - Error: `{"ok":false,"error":"<motivo>"}`
- Actualizar `GET /api/reservas?salaId=<id>` para incluir `"estado":"ACTIVA"` o `"estado":"CANCELADA"` en cada objeto JSON devuelto.

## Criterios de aceptación
1. **Cancelación exitosa:** Dada una reserva `ACTIVA` futura de `test@acme.es`, al cancelar desde `POST /cancelar` o `POST /api/reservas/cancelar` con `email=test@acme.es`, su estado pasa a `CANCELADA` en `reservations.csv` sin borrar la fila.
2. **Liberación de hueco:** Tras cancelar esa reserva, `SalaService.buscarDisponibles` vuelve a incluir esa sala en esa franja horaria y `ReservaService` permite crear una nueva reserva en el mismo horario.
3. **Propiedad del email:** Intentar cancelar la reserva de `test@acme.es` indicando `otro@acme.es` o un email vacío es rechazado y la reserva permanece `ACTIVA`.
4. **Control temporal:** Intentar cancelar una reserva cuya `fecha` y `horaInicio` sean anteriores o iguales a la hora actual (`ahora()`) es rechazado y la reserva permanece `ACTIVA`.
5. **Doble cancelación:** Intentar cancelar una reserva que ya tiene estado `CANCELADA` es rechazado con error explícito.
6. **Tests nuevos:** Añadir en `tests/` pruebas (sin modificar las aserciones existentes) que cubran: cancelación válida, liberación de disponibilidad tras cancelar, rechazo por email distinto, rechazo por reserva pasada o ya iniciada y rechazo por reserva ya cancelada.

## Casos límite y errores
- `reservaId` inexistente o no numérico (`"abc"`, vacío o nulo) → rechazo controlado sin excepciones no capturadas.
- `email` con espacios alrededor (`" test@acme.es "`) o distintas mayúsculas (`"TEST@ACME.ES"`) → se acepta tras `trim()` y comparación `equalsIgnoreCase`.
- `reservations.csv` sin octava columna en filas antiguas → se cargan como `ACTIVA` sin lanzar `ArrayIndexOutOfBoundsException`.
- Motivo o email con caracteres especiales al reescribir CSV → se siguen saneando con `Utils.limpiarCsv`.

## Fuera de alcance
- Implementar inicio de sesión, contraseñas, tokens o sesiones HTTP.
- Permitir que un rol administrador (como Recepción) cancele reservas de otros usuarios sin usar el email titular.
- Refactorizar la duplicación previa de creación de reservas en `ReservaService` (`SALAS-103`) u optimizar el rendimiento de lectura de CSV (`SALAS-104`).