---
trigger: always
---

# SalaFlex — Contexto del proyecto

## Qué es
Aplicación web y API REST interna de ACME S.L. para consultar y reservar salas de reuniones.

## Stack y compilación
- **Lenguaje:** Java estándar (sin dependencias externas ni gestores como Maven/Gradle).
- **Servidor HTTP:** `com.sun.net.httpserver.HttpServer` en `Config.PORT` (8080 por defecto).
- **Persistencia:** Ficheros CSV en UTF-8 separados por `;` dentro de `Config.DATA_DIR` (`data/` por defecto).
- **Vistas:** Plantillas HTML estáticas en `Config.TEMPLATE_DIR` (`templates/` por defecto) procesadas mediante reemplazo de `{{clave}}` por `TemplateEngine`.
- **Scripts:**
  - Compilar: `./build.sh` (compila `src`, `tests` y `tools` en `out/` con `-encoding UTF-8`).
  - Ejecutar tests: `./test.sh` (ejecuta `com.acme.salas.tests.TestMain`).
  - Arrancar servidor: `./run.sh` (ejecuta `com.acme.salas.Main`).

## Arquitectura y flujo de dependencias
- Flujo estricto: `controller` → `service` → `repo` → `model`.
- `Main` instancia manualmente los repositorios, luego los servicios y por último los controladores, registrando las rutas HTTP en `HttpServer`.
- **Restricción de capas:** Los controladores nunca acceden directamente a los repositorios (`Csv*Repository`); toda consulta o escritura pasa por un servicio (`*Service`). *(Nota: `HomeController` actualmente recibe `CsvReservaRepository` por herencia; no replicar este patrón en código nuevo).*

## Esquema de datos CSV (`data/`)
Todos los ficheros tienen cabecera en la primera línea y usan `;` como delimitador:
- `rooms.csv`: `id;nombre;capacidad;planta;equipamiento`
- `users.csv`: `email;nombre;departamento`
- `reservations.csv`: `id;salaId;fecha;horaInicio;horaFin;email;motivo`

## Restricciones globales
- **No añadir librerías ni JARs externos:** Todo debe resolverse con la biblioteca estándar de Java.
- **No modificar `tools/` ni los ficheros oficiales de `data/`** salvo que una especificación lo indique explícitamente.
- **No modificar los tests existentes** salvo petición explícita de la especificación; añadir tests nuevos en clases separadas o métodos adicionales.