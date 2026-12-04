# SALAS-101 — Rechazar reservas que envuelven o solapan completamente a otra existente

## Contexto
Al crear una reserva en una sala y fecha determinadas, el sistema permite registrar reservas cuyo intervalo horario envuelve por completo a una reserva ya existente (por ejemplo, reservar de `09:30` a `11:30` cuando ya existe una reserva de `10:00` a `11:00`). Esto provoca reservas duplicadas en la misma sala y franja horaria.

Existen dos puntos de entrada que crean reservas y ambos deben quedar protegidos:
1. Formulario web: `POST /reservar` (`ReservaController` → `ReservaService.crearDesdeWeb`).
2. API REST: `POST /api/reservas` (`ApiController` → `ReservaService.crearDesdeApi`).

## Reproducción
1. Partir de los datos iniciales donde la sala con `id=1` (Júpiter) tiene una reserva el `2026-06-15` de `10:00` a `11:00`.
2. Intentar crear una nueva reserva para `salaId=1`, `fecha=2026-06-15`, `horaInicio=09:30`, `horaFin=11:30` (con email y motivo válidos) tanto por `ReservaService.crearDesdeWeb` (`POST /reservar`) como por `ReservaService.crearDesdeApi` (`POST /api/reservas`).

## Actual vs Esperado
- **Resultado actual:** `ReservaService.hayConflicto` solo comprueba si `horaInicio` o `horaFin` de la nueva reserva caen dentro de la existente, por lo que una reserva envolvente (`09:30`–`11:30` sobre `10:00`–`11:00`) no se detecta como conflicto y se guarda en `reservations.csv`.
- **Resultado esperado:** Dos reservas en la misma `salaId` y `fecha` entran en conflicto si y solo si sus intervalos semiabiertos se intersecan: `nuevoInicio < existenteFin && nuevoFin > existenteInicio` (medidos en minutos desde medianoche).
  - En `crearDesdeWeb` / `POST /reservar`: rechaza la creación devolviendo el mensaje de conflicto existente (`"<b>Error:</b> la sala ya est&aacute; reservada de " + existente.getHoraInicio() + " a " + existente.getHoraFin() + "."`) sin escribir en `reservations.csv`.
  - En `crearDesdeApi` / `POST /api/reservas`: rechaza la creación devolviendo HTTP `200` con `{"ok":false,"error":"conflicto con una reserva existente de <horaInicio> a <horaFin>"}` sin escribir en `reservations.csv`.

## Criterios de aceptación y casos frontera
Con una reserva existente en `salaId=1`, fecha `2026-06-15`, de `10:00` a `11:00`:
1. **Solape envolvente (`09:30` a `11:30`):** Rechazada tanto en `crearDesdeWeb` como en `crearDesdeApi`.
2. **Solape contenido (`10:15` a `10:45`):** Rechazada en ambos caminos.
3. **Solape exacto (`10:00` a `11:00`):** Rechazada en ambos caminos.
4. **Solape parcial por inicio (`09:30` a `10:30`) y por fin (`10:30` a `11:30`):** Rechazadas en ambos caminos.
5. **Reserva contigua posterior (`11:00` a `12:00`):** Permitida y guardada en ambos caminos (`nuevoInicio == existenteFin` no es conflicto).
6. **Reserva contigua anterior (`09:00` a `10:00`):** Permitida y guardada en ambos caminos (`nuevoFin == existenteInicio` no es conflicto).
7. **Misma franja en distinta sala (`salaId=2`) o distinta fecha (`2026-06-16`):** Permitida y guardada en ambos caminos.
8. **Cobertura de tests:** Añadir en `tests/` nuevos checks (sin modificar las aserciones existentes de `ReservaServiceTest`) que verifiquen explícitamente el rechazo del solape envolvente (`09:30`–`11:30` sobre `10:00`–`11:00`) y la aceptación de reservas contiguas (`09:00`–`10:00` y `11:00`–`12:00`) tanto para `crearDesdeWeb` como para `crearDesdeApi`.

## No regresión
- Todas las validaciones previas de `ReservaService` (sala existente, formato de fecha/hora, `horaFin > horaInicio`, horario permitido `08:00`–`20:00`, email con `@`, motivo no vacío) mantienen exactamente su comportamiento y mensajes actuales.
- Todos los tests existentes en `UtilsTest`, `SalaServiceTest` y `ReservaServiceTest` siguen pasando sin modificaciones al ejecutar `./build.sh && ./test.sh`.

## Fuera de alcance
- Refactorizar la duplicación de validaciones entre `crearDesdeWeb` y `crearDesdeApi`, extraer constantes de horario o eliminar HTML de `ReservaService` (corresponde a `SALAS-103`).
- Implementar cancelación de reservas (corresponde a `SALAS-102`).
- Optimizar el rendimiento de lectura o búsqueda en CSV (corresponde a `SALAS-104`).