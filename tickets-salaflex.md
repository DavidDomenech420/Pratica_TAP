# SalaFlex — Tickets de la práctica

**Contexto.** Acabas de incorporarte al equipo que mantiene **SalaFlex**, la aplicación interna de reserva de salas de reuniones de ACME S.L. La aplicación funciona y se usa a diario, pero fue desarrollada deprisa, sin documentación y sin nadie que cuidara su arquitectura. Del backlog del equipo se han seleccionado los 4 tickets de esta práctica.

**Tu trabajo NO es programar.** Para cada ticket debes producir una **especificación** (con la metodología y plantillas vistas en clase) que un agente de IA pueda ejecutar sin intervención humana. Los tickets están escritos como llegan en la vida real: incompletos, con huecos y con decisiones sin tomar. Detectar esos huecos y resolverlos en tu spec (investigando el código o justificando tus decisiones) es parte del ejercicio y de la evaluación.

---

## SALAS-101 — Se pueden crear reservas solapadas

| Campo | Valor |
|---|---|
| Tipo | Bug |
| Prioridad | Alta |
| Informa | Marta Gómez (Recepción) |
| Componente | Reservas |

**Descripción**

> El lunes pasado se presentaron dos equipos a la vez en la sala Júpiter. Al mirar el sistema, había **dos reservas a la misma hora en la misma sala**: una de Ana de 10:00 a 11:00 y otra de Luis de 09:30 a 11:30 del mismo día. El sistema dejó crear la segunda sin avisar de nada. Otras veces sí que avisa de que la sala está ocupada, no entendemos por qué a veces sí y a veces no.

**Pasos para reproducir** (comprobados por el equipo de soporte):

1. Arrancar la aplicación con los datos de ejemplo (`./run.sh`).
2. Comprobar que la sala **Júpiter (id 1)** ya tiene una reserva el **2026-06-15 de 10:00 a 11:00**.
3. Crear una reserva para la misma sala y fecha de **09:30 a 11:30** (vale tanto el formulario web como `POST /api/reservas`).
4. **Resultado actual:** la reserva se acepta y las dos quedan registradas solapadas.
5. **Resultado esperado:** el sistema debería rechazarla indicando el conflicto.

**Notas de producto**

- Las reservas **contiguas son válidas** y deben seguir permitiéndose: que una reunión termine a las 11:00 y otra empiece a las 11:00 en la misma sala es el uso normal de las salas.
- Los rechazos por conflicto que hoy ya funcionan deben seguir funcionando igual.

---

## SALAS-102 — Cancelación de reservas

| Campo | Valor |
|---|---|
| Tipo | Nueva funcionalidad |
| Prioridad | Media |
| Solicita | Carmen Díaz (RRHH) |
| Componente | Reservas |

**Descripción**

> Ahora mismo **no hay ninguna forma de cancelar una reserva**. Cuando una reunión se cae, la gente escribe a Recepción y Marta borra la línea a mano del fichero de datos, lo cual ya nos ha dado algún susto. Necesitamos que cada persona pueda cancelar sus propias reservas desde la propia aplicación, y que también se pueda hacer desde la API (el equipo de Desarrollo quiere integrarlo con el bot de la intranet).

**Notas sueltas de la reunión con la solicitante**

- Que cada uno pueda cancelar **solo sus reservas** (las que hizo con su email), no las de los demás.
- No tiene sentido cancelar reuniones **que ya han pasado o que ya han empezado**.
- "Estaría bien **no perder el histórico** de lo que se canceló, que luego vienen las discusiones de quién soltó la sala."
- Debería poder hacerse desde la página de la sala, donde se ven las reservas.

**Observación del equipo:** la aplicación no tiene login ni sesiones. Cómo se identifica quién cancela es una de las cosas que el ticket no resuelve.

---

## SALAS-103 — Deuda técnica en ReservaService

| Campo | Valor |
|---|---|
| Tipo | Tarea técnica (refactor) |
| Prioridad | Media |
| Informa | Equipo de desarrollo |
| Componente | Reservas |

**Descripción**

En la última revisión de código se señaló que `ReservaService` se ha vuelto difícil de mantener. Los problemas anotados en la revisión fueron:

- Los dos caminos de creación de reservas (formulario web y API) tienen **las validaciones duplicadas casi línea a línea**, con mensajes de error distintos. Cada vez que cambia una regla hay que tocarla en dos sitios, y ya se nos ha olvidado una vez.
- Hay **números mágicos repetidos** para el horario permitido de reservas.
- El servicio **devuelve texto con formato de presentación** (trozos de HTML para la web, mensajes planos para la API), mezclando lógica de negocio con presentación.

**Restricciones**

- El **comportamiento observable no debe cambiar en absoluto**: mismas reglas, mismos mensajes en pantalla y en la API, mismas respuestas.
- Los **tests existentes deben seguir pasando** sin modificarlos (`./test.sh`).
- Este ticket **no incluye** arreglar bugs ni añadir funcionalidad: si durante el refactor aparece algo sospechoso, se anota y se abre otro ticket.

---

## SALAS-104 — La búsqueda de disponibilidad tarda varios segundos

| Campo | Valor |
|---|---|
| Tipo | Rendimiento |
| Prioridad | Alta |
| Informa | Pedro Santos (Ventas) / IT |
| Componente | Disponibilidad |

**Descripción**

> La pantalla de "Disponibilidad" va bien en las demos, pero con los datos reales de la empresa **cada búsqueda tarda varios segundos** con el navegador en blanco. La gente ha dejado de usarla y vuelve a reservar "a ojo", que es justo lo que queríamos evitar.

**Cómo reproducir el problema**

El proyecto incluye dos herramientas para esto (haz copia de `data/` antes, el generador la sobreescribe):

```
java -cp out com.acme.salas.tools.DataSeeder     # genera el juego de datos oficial: 25 salas y 2.000 reservas
java -cp out com.acme.salas.tools.Benchmark      # arnés oficial de medida (1 calentamiento + 5 búsquedas)
```

**Medición en el entorno de referencia** con el juego de datos oficial y el código actual:

| Métrica | Valor actual |
|---|---|
| Tiempo medio por búsqueda | ~4.100 ms |
| Peor caso | ~4.200 ms |

**Criterio de aceptación**

- Con el mismo juego de datos oficial y el mismo arnés (`Benchmark` sin modificar), el **tiempo medio debe quedar por debajo de 200 ms**.
- Los **resultados de la búsqueda deben ser exactamente los mismos** que antes (mismas salas, en el mismo caso de prueba el arnés indica cuántas salas libres encuentra).
- Los tests existentes deben seguir pasando.

**Restricciones**

- La persistencia **sigue siendo en ficheros CSV**: no se puede introducir una base de datos ni cambiar el formato de los datos.
- No vale eliminar funcionalidad (por ejemplo, quitar la ordenación de los listados o el filtro de capacidad).

---

*Recordatorio: el entregable por ticket es la especificación, no el código. Las specs se ejecutarán en el entorno controlado de la asignatura.*
