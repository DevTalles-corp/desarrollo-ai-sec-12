---
id: rental
status: approved
related:
---

# Alquiler de equipos del catálogo

Se necesita alquilar equipos del catálogo entre una fecha de inicio y una fecha de fin. El sistema debe impedir que un mismo equipo tenga alquileres superpuestos y calcular el importe por día, con la tarifa diaria del equipo, o por semana. Esta spec incluye únicamente la operación de alquilar.

## Requisitos

- R1: Alquilar un equipo existente del catálogo con una fecha de inicio y una fecha de fin. El sistema calcula el importe según la cantidad de días: si el alquiler dura 7 días o más, se cobra por semana, y si dura menos, por día. Además, no permite alquilar un equipo en fechas que se superponen con otro alquiler del mismo equipo.

## Escenarios

### E1 (R1): Alquilar un equipo del catálogo

- **Dado:** Existe un equipo con una tarifa diaria de 100 y sin alquileres.
- **Cuando:** Se solicita su alquiler de 3 días.
- **Entonces:** El alquiler queda registrado y se responde 201 con sus datos y un importe de 300.

### E2 (R1): Cobrar un alquiler por semana

- **Dado:** Existe un equipo con una tarifa diaria de 100 y sin alquileres.
- **Cuando:** Se solicita su alquiler de 10 días.
- **Entonces:** El alquiler queda registrado y se responde 201 con sus datos y un importe de 900: la semana se cobra como 6 días, porque el séptimo es gratis (600), y los 3 días que sobran se cobran por día (300).

### E3 (R1): Rechazar un alquiler superpuesto

- **Dado:** Un equipo ya tiene un alquiler registrado.
- **Cuando:** Se solicita otro alquiler del mismo equipo que empieza el día en que termina el existente.
- **Entonces:** No se registra el nuevo alquiler y se responde 409 con un `ProblemDetail` que informa que el equipo ya está alquilado en fechas superpuestas.

### E4 (R1): Alquilar un equipo en un período no superpuesto

- **Dado:** Un equipo ya tiene un alquiler registrado en otro período.
- **Cuando:** Se solicita otro alquiler del mismo equipo que empieza el día siguiente al que termina el existente.
- **Entonces:** El nuevo alquiler queda registrado y se responde 201 con sus datos.

### E5 (R1): Alquilar otros equipos en las mismas fechas

- **Dado:** Un equipo ya tiene un alquiler registrado en un período determinado y existe otro equipo en el catálogo.
- **Cuando:** Se solicita alquilar el otro equipo en ese mismo período.
- **Entonces:** El nuevo alquiler queda registrado y se responde 201 con sus datos.

### E6 (R1): Rechazar el alquiler de un equipo inexistente

- **Dado:** No existe un equipo con el id solicitado.
- **Cuando:** Se solicita su alquiler.
- **Entonces:** No se registra el alquiler y se responde 404 con un `ProblemDetail` que informa que el equipo no existe.

### E7 (R1): Rechazar un alquiler con la fecha de fin anterior a la de inicio

- **Dado:** Existe un equipo en el catálogo.
- **Cuando:** Se solicita su alquiler con la fecha de fin anterior a la de inicio.
- **Entonces:** No se registra el alquiler y se responde 400 con un `ProblemDetail` que tiene un error para la fecha de fin.

## Fuera de alcance

- Devolver, modificar o cancelar alquileres.
- Consultar o listar alquileres.
- Procesar pagos o emitir facturas.
- Modificar el catálogo de equipos.

## Preguntas abiertas

- ¿Las fechas de inicio y fin son inclusivas y cómo se determina la cantidad de días para calcular el importe diario?
  Respuesta: Las dos fechas cuentan. Del 10 al 12 son 3 días.
- ¿Un alquiler puede comenzar el mismo día en que finaliza otro alquiler del mismo equipo?
  Respuesta: No: ese día ya está alquilado. Puede empezar al día siguiente.
- ¿Cómo se calcula el importe semanal y cómo se cobran los períodos que no abarcan semanas completas?
  Respuesta: Se cobra por semana cuando el alquiler dura 7 días o más; si dura menos, se cobra por día. Cada semana completa se cobra como 6 días de tarifa diaria, porque el séptimo es gratis. Los días que sobran se cobran por día. Con una tarifa de 100, un alquiler de 10 días cuesta una semana (600) más 3 días (300): 900.
- ¿Qué validaciones deben cumplir las fechas: se permiten fechas pasadas o con el mismo día de inicio y fin, y qué respuesta corresponde si la fecha de fin es anterior a la de inicio?
  Respuesta: Las dos fechas son obligatorias. La fecha de inicio no puede ser anterior a hoy, y la de fin no puede ser anterior a la de inicio. El mismo día de inicio y de fin vale: es 1 día. Si una fecha no cumple, se responde 400.
- ¿Qué datos exactos debe incluir la respuesta del alquiler: id, equipo, fechas, modalidad, tarifa aplicada e importe total?
  Respuesta: El id del alquiler, el id del equipo, la fecha de inicio, la fecha de fin, la modalidad de cobro y el importe.
- ¿Registrar un alquiler debe cambiar la disponibilidad del equipo en el catálogo o solo validar la superposición de fechas?
  Respuesta: No cambia: el equipo sigue disponible. Solo se controla que las fechas no se superpongan.
