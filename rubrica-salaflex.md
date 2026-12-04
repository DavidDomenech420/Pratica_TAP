# SalaFlex — Rúbrica de evaluación de la práctica

Esta rúbrica se basa en los criterios vistos en **SDD 1 – Steering Files** y **SDD 2 – Specs**.

## Entregables

| Parte | Entregable | Peso |
|---|---|---|
| **A** | Steering files del proyecto SalaFlex | **30 %** |
| **B** | Una spec por ticket (SALAS-101, 102, 103 y 104) | **50 %** (12,5 % cada una) |
| **C** | Resultado de ejecutar el agente con tus steerings + specs en el entorno controlado | **20 %** |

> **Importante: la nota final depende al 100 % de la defensa oral.** Los porcentajes de esta rúbrica dan una **nota base** orientativa, que es el punto de partida de la defensa. En la entrevista el profesorado confirma, sube o baja cada parte según cómo expliques y justifiques tu entrega. Sin defensa no hay nota.

Cada criterio se puntúa de **0 a 4**:

| Nivel | Significado |
|---|---|
| **4 – Excelente** | Cumple el criterio por completo; un agente podría actuar sin adivinar nada. |
| **3 – Bien** | Cumple el criterio con huecos menores que no cambian el resultado. |
| **2 – Suficiente** | Cumple lo básico, pero deja decisiones importantes al agente o tiene imprecisiones. |
| **1 – Insuficiente** | Intento vago, genérico o con errores que llevarían al agente a un resultado incorrecto. |
| **0** | No entregado, o no tiene relación con el criterio. |

La nota base de cada parte es la media ponderada de sus criterios, escalada a su peso.

---

## Parte A — Steering files (30 %)

| # | Criterio | Peso en A | 4 – Excelente | 2 – Suficiente | 1 – Insuficiente |
|---|---|---|---|---|---|
| A1 | **Cobertura** | 20 % | Describe qué es la aplicación, sus capas y quién llama a quién, el stack con versiones, las convenciones (nombres, paquetes, errores, tests) y las restricciones con su porqué. | Cubre arquitectura y stack, pero faltan convenciones o restricciones. | Solo una descripción general del proyecto. |
| A2 | **Especificidad** | 20 % | Reglas concretas y verificables, que solo valen para SalaFlex (p. ej. cómo se construyen las respuestas de la API, dónde vive la validación, cómo se escribe un test con el mini-framework del proyecto). | Mezcla reglas concretas con frases genéricas ("código limpio", "buenas prácticas"). | Casi todo valdría para cualquier proyecto. |
| A3 | **Consistencia** | 15 % | Ninguna regla contradice a otra, ni dentro de un fichero ni entre ficheros. Las reglas por tipo de fichero no contradicen el contexto común. | Hay alguna tensión menor entre ficheros. | Hay reglas opuestas sobre el mismo tema. |
| A4 | **Utilidad real** | 15 % | Un agente puede actuar solo con ese texto, sin ambigüedad. Escribe lo que no se deduce leyendo el código y no repite lo que sí se deduce. | Útil, pero con partes ambiguas o que copian el código. | El agente no ganaría nada leyéndolo. |
| A5 | **Convención vs defecto** | 15 % | Distingue lo que hay que mantener de lo que no hay que repetir. Ante código inconsistente, elige una regla y la justifica. No convierte en norma ninguna mala práctica del código heredado. | Detecta algunos defectos, pero documenta otros como si fueran convenciones. | Describe el código tal cual, defectos incluidos, como norma a seguir. |
| A6 | **Triggers y organización** | 15 % | Un fichero siempre activo con el contexto común y uno por área o tipo de fichero (Java backend, plantillas HTML, tests…), con triggers que encajan con la estructura real de carpetas, sin solapes y sin cargar reglas donde no aplican. | Triggers razonables con algún solape o alguno demasiado amplio. | Todo en un solo fichero `always`, o triggers que no corresponden a la estructura real. |

---

## Parte B — Specs (50 %)

Cada spec se evalúa con los criterios comunes **B1–B6** (70 % de la nota de la spec) y con el criterio específico del ticket **B7** (30 %).

### Criterios comunes

| # | Criterio | Peso en la spec | 4 – Excelente | 2 – Suficiente | 1 – Insuficiente |
|---|---|---|---|---|---|
| B1 | **Plantilla adecuada al tipo de tarea** | 5 % | Usa la estructura del tipo de ticket: *bug* (contexto · reproducción · actual/esperado · no regresión · fuera de alcance), *funcionalidad* (contexto · objetivo · criterios · casos límite · integración · fuera de alcance), *refactor* (contexto · mejora · invariante · verificación · fuera de alcance), *rendimiento* (contexto · métrica inicial · métrica objetivo · cómo se mide · fuera de alcance). | Falta alguna sección relevante para el tipo. | Plantilla genérica o ninguna estructura. |
| B2 | **Claridad** | 10 % | Dos personas lo implementarían igual. No hay palabras sin medida ("correcto", "rápido", "bien"). | Hay alguna ambigüedad que obliga al agente a decidir. | Muchas interpretaciones posibles. |
| B3 | **Criterios de aceptación verificables** | 20 % | Cada criterio se puede comprobar sin discusión, con una entrada y una salida concretas, convertible en test o en pasos manuales con resultado esperado. Exige tests nuevos donde la suite actual no cubre el caso. | Hay criterios verificables, pero mezclados con otros vagos. | Criterios del tipo "debe funcionar bien". |
| B4 | **Completitud: casos límite y errores** | 15 % | Cubre los casos límite y de error relevantes (entrada vacía, valores frontera, fallos), y dice qué debe seguir funcionando igual. | Cubre el caso principal y algunos límites. | Solo el caso feliz. |
| B5 | **Alcance** | 10 % | Pide lo necesario y nada más. Tiene una sección "fuera de alcance" explícita y no se cuela trabajo de otros tickets. | Algo de más o de menos, sin consecuencias graves. | Scope creep evidente, o deja fuera parte esencial del ticket. |
| B6 | **Coherencia con el steering y economía** | 10 % | Respeta las reglas de los steerings sin repetirlas. Dice *qué* conseguir, no *cómo* programarlo línea a línea. Es breve para lo que resuelve. | Repite partes del steering o dicta implementación en algún punto. | Contradice el steering, o es un texto inflado o código disfrazado de spec. |

### Criterio específico por ticket (B7) — 30 % de la spec

| Ticket | Tipo | Qué se evalúa en B7 |
|---|---|---|
| **SALAS-101** | Bug | Define de forma precisa y comprobable cuándo dos reservas entran en conflicto, incluyendo los casos frontera que el ticket menciona. Indica todos los caminos por los que se crea una reserva y los cubre. Fija qué no debe cambiar y cómo se protege con tests. |
| **SALAS-102** | Funcionalidad | Toma y **justifica** las decisiones que el ticket deja abiertas (qué pasa con lo cancelado, cómo se identifica quién cancela sin login, qué significa "ya ha empezado", contrato exacto del endpoint y de la acción web). Describe el impacto en los datos existentes y en el resto de funcionalidades. Reconoce las limitaciones en lugar de inventar sistemas enteros. |
| **SALAS-103** | Refactor | Convierte "el comportamiento no cambia" en algo comprobable (qué se compara y cómo). Define la mejora de forma visible. Mantiene el alcance: no arregla ni añade nada, aunque encuentre problemas. |
| **SALAS-104** | Rendimiento | Usa el arnés y el dataset oficiales como criterio, con métrica inicial, objetivo y procedimiento de medida reproducible. Exige resultados idénticos y prohíbe expresamente las "optimizaciones" que cambian el resultado o la forma de medir. Respeta las restricciones del ticket. |

---

## Parte C — Ejecución en el entorno controlado (20 %)

El profesorado coloca tus steerings y la spec de cada ticket en una copia limpia del repositorio y ejecuta el agente sin intervención (mismo agente, modelo y configuración para todos).

| # | Criterio | Peso en C | Cómo se mide |
|---|---|---|---|
| C1 | **Compila y pasa la suite** | 20 % | `./build.sh && ./test.sh` sin errores; los tests existentes siguen pasando y **no se han modificado** (salvo que la spec pida tests nuevos). |
| C2 | **Cumple el ticket** | 45 % | Se aplica la verificación funcional de cada ticket (pruebas manuales, `curl` y arnés oficial). Por ticket: 4 = todo correcto · 2 = parcial · 0 = no cumple o rompe otra cosa. |
| C3 | **Diff limpio y dentro del alcance** | 20 % | El diff solo toca lo que la spec pide y sigue las reglas del steering. Penaliza los cambios no pedidos, los ficheros de medida o datos modificados y las dependencias nuevas. |
| C4 | **Coste en tokens** | 15 % | Mediana de 2–3 ejecuciones por ticket, comparada con el resto del grupo: cuartil inferior = 4 · segundo = 3 · tercero = 2 · superior = 1. **Solo puntúa si C2 ≥ 2** en ese ticket (barato pero incorrecto no cuenta). |

---

## Defensa oral (determina la nota final)

La defensa no tiene un porcentaje propio: es el momento en que se fija la nota. Se parte de la **nota base** calculada con las partes A, B y C y, para cada parte, se revisa durante la entrevista:

| Resultado de la defensa | Efecto sobre la parte |
|---|---|
| Explica y defiende cada decisión, sabe qué partes del código la motivan y qué alternativas descartó | Se **confirma** la nota base, y se puede **subir** si justifica bien decisiones que en el papel parecían dudosas |
| Explica lo principal, pero duda en las decisiones de diseño o en los casos límite | Se **ajusta a la baja** en los criterios donde no ha sabido responder |
| No reconoce o no entiende el contenido de su propia entrega | Esa parte se **limita a un máximo de 2/4**, o se puede anular si es evidente que no es trabajo propio |
| No se presenta a la defensa | La práctica queda **sin nota** |

---

## Penalizaciones generales

| Situación | Efecto |
|---|---|
| La spec pide modificar los tests existentes, el arnés de medida o el dataset oficial para "cumplir" el criterio | B7 del ticket = 0 |
| La spec de un ticket arregla o implementa lo que corresponde a otro ticket | B5 del ticket ≤ 1 |
| Spec que es básicamente código (dicta la implementación línea a línea) | B6 ≤ 1 |
| Steerings o specs claramente generados y entregados sin revisar (contradicciones, clases o métodos inventados, que no existen en el proyecto) | Criterio afectado ≤ 1 |
| Entrega fuera de plazo | Según la normativa de la asignatura |

---

## Hoja de puntuación

| Parte | Criterios | Puntuación (0–4) | Nota base | Nota tras la defensa |
|---|---|---|---|---|
| A — Steering (30 %) | A1 · A2 · A3 · A4 · A5 · A6 | | /3 | /3 |
| B — SALAS-101 (12,5 %) | B1 · B2 · B3 · B4 · B5 · B6 · B7 | | /1,25 | /1,25 |
| B — SALAS-102 (12,5 %) | B1 · B2 · B3 · B4 · B5 · B6 · B7 | | /1,25 | /1,25 |
| B — SALAS-103 (12,5 %) | B1 · B2 · B3 · B4 · B5 · B6 · B7 | | /1,25 | /1,25 |
| B — SALAS-104 (12,5 %) | B1 · B2 · B3 · B4 · B5 · B6 · B7 | | /1,25 | /1,25 |
| C — Ejecución (20 %) | C1 · C2 · C3 · C4 | | /2 | /2 |
| **Total** | | | **/10** | **/10 (nota final)** |

*Nota base de una parte = (Σ peso del criterio × puntuación / 4) × peso de la parte × 10. La nota final es la que queda en la última columna después de la defensa.*
