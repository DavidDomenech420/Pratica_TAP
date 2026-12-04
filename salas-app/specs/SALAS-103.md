# SALAS-103 — Refactorización de ReservaService (duplicación, constantes y separación de presentación)

## Contexto
`ReservaService` concentra la lógica de creación de reservas desde web (`crearDesdeWeb`) y desde API (`crearDesdeApi`), pero presenta deuda técnica que dificulta su mantenimiento:
1. Toda la secuencia de validación, comprobación de conflictos y guardado está duplicada línea a línea entre ambos métodos.
2. Los límites del horario permitido (`480` y `1200` minutos) aparecen como números mágicos repetidos.
3. `crearDesdeWeb` devuelve cadenas con formato HTML (`<b>Error:</b>` y entidades HTML), mezclando lógica de negocio con presentación.

## Mejora estructural deseada
1. **Unificar el flujo de validación y creación:** Extraer la validación común, comprobación de disponibilidad y persistencia de la reserva a un único flujo interno dentro de `ReservaService` (por ejemplo mediante un método privado y un identificador/tipo de error de dominio), eliminando la duplicación entre el camino web y el camino API.
2. **Eliminar números mágicos:** Sustituir los literales `480` y `1200` por constantes privadas con nombre descriptivo en `ReservaService` (por ejemplo `HORA_APERTURA_MIN = 8 * 60` y `HORA_CIERRE_MIN = 20 * 60`).
3. **Separar presentación de negocio:** Hacer que `ReservaService` devuelva exclusivamente mensajes de error en texto plano (sin etiquetas `<b>` ni entidades HTML como `&aacute;` o `&aacute;`), trasladando el formateo HTML (`<b>Error:</b> ...`) a `ReservaController` cuando renderiza el error en la vista `reservar.html`.
4. **Visibilidad de la mejora:** `ReservaService` queda sin bloques duplicados de validación/guardado, sin literales numéricos de horario dispersos y sin ninguna etiqueta HTML en su código fuente.

## Invariante (comportamiento observable idéntico)
- **Firmas públicas preservadas:** `ReservaService.listarPorSala(int)`, `ReservaService.crearDesdeWeb(Map<String, String>)` y `ReservaService.crearDesdeApi(Map<String, String>)` mantienen exactamente sus firmas y valores de retorno (`null` en éxito, mensaje de error no nulo en fallo).
- **Reglas de negocio sin cambios:** El orden de las validaciones, las condiciones de aceptación/rechazo (incluida la lógica actual de `hayConflicto`) y los datos escritos en `reservations.csv` son idénticos a los actuales.
- **Salidas idénticas en ambos canales:**
  - En `POST /reservar` (HTML): Ante cada error de validación o conflicto, la página devuelta por `ReservaController` muestra exactamente el mismo HTML visible que antes (`<div class='error'><b>Error:</b> ...</div>` con los mismos textos y entidades).
  - En `POST /api/reservas` (JSON): Ante cada error o éxito, devuelve exactamente el mismo JSON (`{"ok":true}` o `{"ok":false,"error":"..."}` con los mismos mensajes planos).

## Verificación
1. **Suite existente intacta:** Ejecutar `./build.sh && ./test.sh` debe compilar sin errores y pasar al 100 % todas las aserciones de `UtilsTest`, `SalaServiceTest` y `ReservaServiceTest` **sin haber modificado ninguna línea de los tests existentes**.
2. **Inspección de código en `ReservaService.java`:**
   - No contiene etiquetas HTML (`<b>`, `</b>`, `&aacute;`, etc.).
   - No contiene los literales mágicos `480` ni `1200` dentro de los métodos de validación.
   - La lógica de validación y guardado de reservas aparece escrita en un único lugar.
3. **Tests adicionales de equivalencia de mensajes:** Añadir una nueva clase de test (por ejemplo `ReservaRefactorTest` invocada desde `TestMain`) que verifique para cada caso de error (sala vacía, sala inexistente, fecha inválida, hora inválida, fin <= inicio, fuera de horario, email sin `@`, motivo vacío y conflicto) que `crearDesdeWeb` devuelve texto plano sin etiquetas HTML y `crearDesdeApi` devuelve exactamente los mensajes esperados.

## Fuera de alcance
- Corregir el bug de reservas solapadas envolventes en `hayConflicto` (corresponde a `SALAS-101`; la lógica de `hayConflicto` no debe alterarse en este ticket).
- Añadir cancelación de reservas (corresponde a `SALAS-102`).
- Optimizar el acceso a `CsvReservaRepository` o `SalaService` (corresponde a `SALAS-104`).
- Modificar `ApiController`, `SalaService` o los repositorios CSV.