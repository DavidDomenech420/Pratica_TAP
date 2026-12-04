---
trigger: templates/**
---

# Convenciones de Plantillas HTML (`templates/`)

## Motor de plantillas
- `TemplateEngine.render(nombre, variables)` realiza únicamente reemplazo literal de texto `{{clave}}` por su valor en el `Map<String, String>`.
- **Limitación estricta:** No existen condicionales (`if`), bucles (`for`) ni includes dentro de los `.html`. Cualquier tabla dinámica, fila o bloque condicional debe generarse como `String` HTML en el controlador correspondiente (escapando valores con `Utils.html(...)`) e inyectarse mediante una variable `{{nombreVariable}}`.

## Estructura y estilos
- Todas las vistas son documentos HTML5 completos (`<!DOCTYPE html>`, `<html lang="es">`, `<meta charset="utf-8">`) con estilos CSS embebidos en `<style>` dentro de `<head>`.
- Mantener la barra de navegación superior común (`<div class="nav">`) con los enlaces `/`, `/salas`, `/reservar`, `/disponibilidad` y el contenedor principal `<div class="contenido">`.
- Los mensajes de error visibles al usuario se muestran dentro de `<div class="error">...</div>` (reemplazando un placeholder `{{error}}` que debe quedar vacío `""` cuando no hay error).
- **Prohibido:** No incluir lógica de negocio ni JavaScript complejo en las plantillas; los formularios usan peticiones HTTP estándar (`GET` o `POST` con `application/x-www-form-urlencoded`).