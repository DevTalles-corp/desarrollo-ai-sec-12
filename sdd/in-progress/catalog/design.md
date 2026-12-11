---
id: catalog
status: approved
---

# Catálogo de equipos para alquilar

## Resumen

`EquipmentController` expone el alta, el listado y la consulta por id, y delega en `EquipmentService`. El service valida las reglas de negocio, coordina las transacciones y usa `EquipmentRepository` y `EquipmentMapper` para persistir entidades `Equipment` y devolver DTOs. `GlobalExceptionHandler` transforma los errores de validación y las excepciones del catálogo en respuestas `ProblemDetail`.

## Endpoints

| Método | Ruta | Recibe | Devuelve |
|--------|------|--------|----------|
| POST | `/api/v1/equipment` | `EquipmentRequest` | `EquipmentResponse` |
| GET | `/api/v1/equipment` | Sin cuerpo | `List<EquipmentResponse>` |
| GET | `/api/v1/equipments/{id}` | Sin cuerpo; `Long id` en la ruta | `EquipmentResponse` |

## Modelo de datos

- **Tabla:** `equipment`.
  - **Columnas:**
    - `id BIGSERIAL`: clave primaria generada por PostgreSQL.
    - `name VARCHAR(100) NOT NULL`: nombre del equipo.
    - `serial VARCHAR(50) NOT NULL UNIQUE`: número de serie con unicidad sensible a mayúsculas y minúsculas.
    - `daily_rate NUMERIC(19, 2) NOT NULL CHECK (daily_rate > 0)`: tarifa diaria con dos decimales.
    - `status VARCHAR(20) NOT NULL`: estado de disponibilidad persistido como texto; el alta guarda `AVAILABLE`.
- **Migración:** `V1__create_equipment.sql`.

## Clases por capa

### `catalog.controller`

- `EquipmentController`: define `createEquipment`, `listEquipments` y `getEquipmentById`; marca el alta con `@Valid` y trabaja únicamente con DTOs.

### `catalog.service`

- `EquipmentService`: define `createEquipment`, `listEquipments` y `findEquipment`. En el alta comprueba que el serial no exista, asigna `AVAILABLE` y guarda el equipo; en el listado devuelve todos los equipos ordenados por id ascendente; en la consulta lanza `EquipmentNotFoundException` si el id no existe. Sus métodos coordinan la transacción.

### `catalog.repository`

- `EquipmentRepository`: extiende `JpaRepository<Equipment, Long>` y declara `existsBySerial(String serial)` y `findAllByOrderByIdAsc()`.

### `catalog.model`

- `Equipment`: entidad JPA con `id`, `name`, `serial`, `dailyRate` y `status`; genera el id con `GenerationType.IDENTITY` y persiste el enum con `EnumType.STRING`.
- `EquipmentStatus`: enum con `AVAILABLE`. Esta spec solo asigna `AVAILABLE` durante el alta y no agrega transiciones de estado.

### `catalog.dto`

- `EquipmentRequest`: record con `name`, `serial` y `dailyRate`. Valida nombre y serial con `@NotBlank` y sus longitudes máximas de 100 y 50; valida la tarifa con `@NotNull`, `@DecimalMin(value = "0.0", inclusive = false)` y `@Digits(integer = 17, fraction = 2)`.
- `EquipmentResponse`: record con `id`, `name`, `serial`, `dailyRate` y `status`.

### `catalog.mapper`

- `EquipmentMapper`: componente con `toEntity` y `toResponse`; solo convierte datos y deja el estado inicial a cargo del service.

### `catalog.exception`

- `EquipmentNotFoundException`: extiende `NotFoundException` e informa `No existe el equipo con id <id>`.
- `DuplicateEquipmentSerialException`: extiende `BusinessRuleException` e informa que el número de serie ya existe.

### `shared.error`

- `NotFoundException`: excepción base para recursos inexistentes.
- `BusinessRuleException`: excepción base para reglas de negocio incumplidas.
- `GlobalExceptionHandler`: advice global que responde las dos excepciones base, la validación de requests con la propiedad `errors` y los errores inesperados con un `ProblemDetail` genérico, registrando la traza.

## Alternativas

- **Decisión:** Representar la disponibilidad del equipo.
  - **Opción elegida:** El enum `EquipmentStatus`, persistido como texto.
  - **Opciones descartadas:** Un booleano `available`.
  - **Motivo:** El enum expresa el estado con palabras del dominio y permite sumar estados sin cambiar el tipo de la columna.
- **Decisión:** Garantizar la unicidad del número de serie.
  - **Opción elegida:** Comprobar `existsBySerial` en el service y mantener la restricción `UNIQUE` en PostgreSQL, sin normalizar mayúsculas ni espacios.
  - **Opciones descartadas:** Confiar solo en la restricción de base o resolver la unicidad únicamente en memoria.
  - **Motivo:** La comprobación del service permite lanzar la excepción de negocio y la restricción conserva la integridad ante escrituras concurrentes.
- **Decisión:** Representar la tarifa diaria.
  - **Opción elegida:** `BigDecimal` en Java y `NUMERIC(19, 2)` en PostgreSQL.
  - **Opciones descartadas:** `double`, `float` y tipos de punto flotante en la base.
  - **Motivo:** Los tipos decimales exactos evitan errores de redondeo y respetan los dos decimales definidos por la spec.
- **Decisión:** Ordenar el listado por id ascendente.
  - **Opción elegida:** La consulta derivada `findAllByOrderByIdAsc()` del repository.
  - **Opciones descartadas:** Ordenar en memoria en el service o en el controller.
  - **Motivo:** El orden es parte del acceso a datos y queda explícito en una única consulta.
