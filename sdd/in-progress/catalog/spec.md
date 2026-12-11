---
id: catalog
status: draft
related:
---

# Catálogo de equipos para alquilar

Se necesita un catálogo para registrar equipos disponibles para alquilar y consultarlos. Cada equipo tiene un id, un nombre, un número de serie único, una tarifa diaria y un estado de disponibilidad. Esta spec incluye el alta de equipos, el listado completo y la consulta por id.

## Requisitos

- R1: Dar de alta un equipo con su nombre, número de serie y tarifa diaria. El sistema debe asignarle un id y dejarlo disponible para alquilar.
- R2: Impedir que existan dos equipos con el mismo número de serie.
- R3: Listar todos los equipos registrados con su id, nombre, número de serie, tarifa diaria y disponibilidad.
- R4: Consultar un equipo por su id y devolver su id, nombre, número de serie, tarifa diaria y disponibilidad.

## Escenarios

### E1 (R1): Dar de alta un equipo

- **Dado:** No existe otro equipo con el mismo número de serie.
- **Cuando:** Se solicita el alta de un equipo con nombre, número de serie y tarifa diaria.
- **Entonces:** El equipo queda registrado con un id asignado y disponible para alquilar, y se responde 201 con sus datos.

### E2 (R2): Rechazar un número de serie duplicado

- **Dado:** Existe un equipo con un número de serie determinado.
- **Cuando:** Se solicita el alta de otro equipo con ese mismo número de serie.
- **Entonces:** El alta se rechaza, no se registra el nuevo equipo y se responde 409 con un `ProblemDetail` que informa que el número de serie ya existe.

### E3 (R3): Listar todos los equipos

- **Dado:** Existen equipos registrados.
- **Cuando:** Se solicita el listado de equipos.
- **Entonces:** Se responde 200 con todos los equipos y los datos definidos en R3.

### E4 (R3): Listar el catálogo sin equipos

- **Dado:** No existen equipos registrados.
- **Cuando:** Se solicita el listado de equipos.
- **Entonces:** Se responde 200 con una lista vacía.

### E5 (R4): Consultar un equipo existente

- **Dado:** Existe un equipo con un id conocido.
- **Cuando:** Se solicita ese equipo por su id.
- **Entonces:** Se responde 200 con los datos definidos en R4.

### E6 (R4): Consultar un equipo inexistente

- **Dado:** No existe un equipo con el id solicitado.
- **Cuando:** Se solicita ese equipo por su id.
- **Entonces:** Se responde 404 con un `ProblemDetail` que informa que el equipo no existe.

## Fuera de alcance

- Modificar o eliminar equipos.
- Alquilar o devolver equipos y cambiar su disponibilidad después del alta.
- Buscar o filtrar equipos por otros criterios.

## Preguntas abiertas

- ¿Qué validaciones deben cumplir el nombre y el número de serie: longitud, caracteres permitidos y tratamiento de espacios?
  Respuesta: pendiente
- ¿La unicidad del número de serie debe distinguir mayúsculas de minúsculas?
  Respuesta: pendiente
- ¿Qué moneda, precisión y valor mínimo debe tener la tarifa diaria?
  Respuesta: pendiente
- ¿El listado debe tener un orden determinado?
  Respuesta: pendiente
