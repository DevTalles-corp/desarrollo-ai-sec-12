---
id: rental
status: draft
related:
---

# Alquiler de equipos del catálogo

Se necesita alquilar equipos del catálogo entre una fecha de inicio y una fecha de fin. El sistema debe impedir que un mismo equipo tenga alquileres superpuestos y calcular el importe por día, con la tarifa diaria del equipo, o por semana. Esta spec incluye únicamente la operación de alquilar.

## Requisitos

- R1: Alquilar un equipo existente del catálogo con una fecha de inicio, una fecha de fin y una modalidad de cobro, por día o por semana. El sistema calcula el importe según la modalidad y no permite alquilar un equipo en fechas que se superponen con otro alquiler del mismo equipo.

## Escenarios

### E1 (R1): Alquilar un equipo del catálogo

- **Dado:** Existe un equipo en el catálogo y no tiene alquileres que se superpongan con el período solicitado.
- **Cuando:** Se solicita su alquiler con fecha de inicio, fecha de fin y cobro por día.
- **Entonces:** El alquiler queda registrado y se responde 201 con sus datos y el importe calculado con la tarifa diaria del equipo.

### E2 (R1): Cobrar un alquiler por semana

- **Dado:** Existe un equipo en el catálogo y el período solicitado está disponible.
- **Cuando:** Se solicita su alquiler con cobro por semana.
- **Entonces:** Se calcula el importe con la modalidad semanal y se responde 201 con los datos del alquiler y su importe.

### E3 (R1): Rechazar un alquiler superpuesto

- **Dado:** Un equipo ya tiene un alquiler registrado.
- **Cuando:** Se solicita otro alquiler del mismo equipo para un período que se superpone con el existente.
- **Entonces:** No se registra el nuevo alquiler y se responde 409 con un `ProblemDetail` que informa que el equipo ya está alquilado en fechas superpuestas.

### E4 (R1): Alquilar un equipo en un período no superpuesto

- **Dado:** Un equipo ya tiene un alquiler registrado en otro período.
- **Cuando:** Se solicita otro alquiler del mismo equipo para un período que no se superpone.
- **Entonces:** El nuevo alquiler queda registrado y se responde 201 con sus datos.

### E5 (R1): Alquilar otros equipos en las mismas fechas

- **Dado:** Un equipo ya tiene un alquiler registrado en un período determinado y existe otro equipo en el catálogo.
- **Cuando:** Se solicita alquilar el otro equipo en ese mismo período.
- **Entonces:** El nuevo alquiler queda registrado y se responde 201 con sus datos.

### E6 (R1): Rechazar el alquiler de un equipo inexistente

- **Dado:** No existe un equipo con el id solicitado.
- **Cuando:** Se solicita su alquiler.
- **Entonces:** No se registra el alquiler y se responde 404 con un `ProblemDetail` que informa que el equipo no existe.

## Fuera de alcance

- Devolver, modificar o cancelar alquileres.
- Consultar o listar alquileres.
- Procesar pagos o emitir facturas.
- Modificar el catálogo de equipos.

## Preguntas abiertas

- ¿Las fechas de inicio y fin son inclusivas y cómo se determina la cantidad de días para calcular el importe diario?
  Respuesta: <pendiente>
- ¿Un alquiler puede comenzar el mismo día en que finaliza otro alquiler del mismo equipo?
  Respuesta: <pendiente>
- ¿Cómo se calcula el importe semanal y cómo se cobran los períodos que no abarcan semanas completas?
  Respuesta: <pendiente>
- ¿Qué validaciones deben cumplir las fechas: se permiten fechas pasadas o con el mismo día de inicio y fin, y qué respuesta corresponde si la fecha de fin es anterior a la de inicio?
  Respuesta: <pendiente>
- ¿Qué datos exactos debe incluir la respuesta del alquiler: id, equipo, fechas, modalidad, tarifa aplicada e importe total?
  Respuesta: <pendiente>
- ¿Registrar un alquiler debe cambiar la disponibilidad del equipo en el catálogo o solo validar la superposición de fechas?
  Respuesta: <pendiente>
