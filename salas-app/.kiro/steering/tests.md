---
trigger: tests/**
---

# Convenciones de Tests (`tests/com/acme/salas/tests/`)

## Mini-framework propio
- No se usa JUnit. Los tests utilizan exclusivamente `MiniTest`:
  - `MiniTest.check(String nombre, boolean condicion)`
  - `MiniTest.checkEquals(String nombre, Object esperado, Object real)`
- Cada clase de test expone un método `public static void run() throws Exception` y debe invocarse explícitamente desde `TestMain.main` antes de `System.exit(MiniTest.resumen())`.

## Aislamiento de datos
- Antes de ejecutar pruebas que lean o escriban CSV, llamar siempre a `Fixtures.prepararDatos()`.
- `Fixtures.prepararDatos()` crea un directorio temporal con datos aislados (`rooms.csv` con 3 salas, `users.csv` con `test@acme.es`, `reservations.csv` con 2 reservas) y redirige `Config.DATA_DIR` a dicho directorio para no alterar `data/`.
- Si se implementan cachés en repositorios o servicios, deben reaccionar a cambios en `Config.DATA_DIR` para no romper el aislamiento entre tests que llaman a `Fixtures.prepararDatos()`.

## Reglas para añadir tests
- **Nunca modificar ni borrar aserciones existentes** en `UtilsTest`, `SalaServiceTest` o `ReservaServiceTest`.
- Añadir nuevos métodos o clases de test (`*Test.java`) invocándolos en `TestMain.java`, verificando que `./build.sh && ./test.sh` termina con código de salida `0`.