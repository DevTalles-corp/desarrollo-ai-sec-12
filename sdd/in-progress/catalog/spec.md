---
id: catalog
status: approved
related:
---

# Catálogo de equipos para alquilar

Se necesita un catálogo para registrar equipos disponibles para **alquilar** y consultarlos. Cada equipo tiene un id, un nombre, un número de serie único, una tarifa diaria y un estado de disponibilidad. Esta spec incluye el alta de equipos, el listado completo y la consulta por id.

## Requisitos

- R1: Dar de alta un equipo con su nombre, número de serie y tarifa diaria. El sistema le asigna un id, lo deja disponible para alquilar y no permite dos equipos con el mismo número de serie.
- R2: Listar todos los equipos registrados con su id, nombre, número de serie, tarifa diaria y disponibilidad.
- R3: Consultar un equipo por su id y devolver su id, nombre, número de serie, tarifa diaria y disponibilidad.

## Escenarios

### E1 (R1): Dar de alta un equipo

- **Dado:** No existe otro equipo con el mismo número de serie.
- **Cuando:** Se solicita el alta de un equipo con nombre, número de serie y tarifa diaria.
- **Entonces:** El equipo queda registrado con un id asignado y disponible para alquilar, y se responde 201 con sus datos.

### E2 (R1): Rechazar un número de serie duplicado

- **Dado:** Existe un equipo con un número de serie determinado.
- **Cuando:** Se solicita el alta de otro equipo con ese mismo número de serie.
- **Entonces:** El alta se rechaza, no se registra el nuevo equipo y se responde 409 con un `ProblemDetail` que informa que el número de serie ya existe.

### E3 (R2): Listar todos los equipos

- **Dado:** Existen equipos registrados.
- **Cuando:** Se solicita el listado de equipos.
- **Entonces:** Se responde 200 con todos los equipos y los datos definidos en R2. Los equipos van ordenados por id, de menor a mayor.

### E4 (R2): Listar el catálogo sin equipos

- **Dado:** No existen equipos registrados.
- **Cuando:** Se solicita el listado de equipos.
- **Entonces:** Se responde 200 con una lista vacía.

### E5 (R3): Consultar un equipo existente

- **Dado:** Existe un equipo con un id conocido.
- **Cuando:** Se solicita ese equipo por su id.
- **Entonces:** Se responde 200 con los datos definidos en R3.

### E6 (R3): Consultar un equipo inexistente

- **Dado:** No existe un equipo con el id solicitado.
- **Cuando:** Se solicita ese equipo por su id.
- **Entonces:** Se responde 404 con un `ProblemDetail` que informa que el equipo no existe.

### E7 (R1): Rechazar un alta sin nombre

- **Dado:** No existe ningún equipo.
- **Cuando:** Se solicita el alta con el nombre vacío.
- **Entonces:** No se registra el equipo y se responde 400 con un `ProblemDetail` que tiene un error para el nombre.

### E8 (R1): Rechazar un alta con la tarifa en cero

- **Dado:** No existe ningún equipo.
- **Cuando:** Se solicita el alta con la tarifa diaria en cero.
- **Entonces:** No se registra el equipo y se responde 400 con un `ProblemDetail` que tiene un error para la tarifa diaria.

## Fuera de alcance

- Modificar o eliminar equipos.
- Alquilar o devolver equipos y cambiar su disponibilidad después del alta.
- Buscar o filtrar equipos por otros criterios.

## Preguntas abiertas

- ¿Qué validaciones deben cumplir el nombre y el número de serie: longitud, caracteres permitidos y tratamiento de espacios?
  Respuesta: El nombre y el número de serie son obligatorios. Un valor vacío o con solo espacios no vale. El nombre tiene hasta 100 caracteres y el número de serie, hasta 50.
- ¿La unicidad del número de serie debe distinguir mayúsculas de minúsculas?
  Respuesta: Sí, distingue mayúsculas de minúsculas.
- ¿Qué moneda, precisión y valor mínimo debe tener la tarifa diaria?
  Respuesta: La tarifa diaria tiene dos decimales y es mayor que cero. Hay una sola moneda, y no se guarda en el equipo.
- ¿El listado debe tener un orden determinado?
  Respuesta: Sí: por id, de menor a mayor.
