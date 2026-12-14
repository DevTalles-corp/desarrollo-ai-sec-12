---
id: rental
status: approved
---

# Alquiler de equipos del catálogo

## Resumen

`RentalController` expone el alta de alquileres, valida el request y delega en `RentalService`. El service obtiene la tarifa diaria mediante `CatalogApi`, calcula la duración inclusiva, comprueba superposiciones con `RentalRepository`, selecciona una `PricingStrategy` y persiste una entidad `Rental` mediante `RentalMapper` y el repository. Una restricción de exclusión en PostgreSQL conserva la integridad cuando dos pedidos del mismo equipo llegan al mismo tiempo. `EquipmentService` implementa el puerto del catálogo y `GlobalExceptionHandler` transforma las validaciones y excepciones existentes en respuestas `ProblemDetail`.

## Endpoints

| Método | Ruta | Recibe | Devuelve |
|--------|------|--------|----------|
| POST | `/api/v1/rentals` | `RentalRequest` | `RentalResponse` |

## Modelo de datos

- **Tabla:** `rental`.
  - **Columnas:**
    - `id BIGSERIAL`: clave primaria generada por PostgreSQL.
    - `equipment_id BIGINT NOT NULL`: id del equipo alquilado y clave foránea hacia `equipment(id)`.
    - `start_date DATE NOT NULL`: primer día del alquiler, incluido en el período.
    - `end_date DATE NOT NULL`: último día del alquiler, incluido en el período.
    - `pricing_mode VARCHAR(20) NOT NULL`: modalidad calculada, persistida como `DAILY` o `WEEKLY`.
    - `amount NUMERIC(19, 2) NOT NULL`: importe total calculado con dos decimales.
  - **Restricciones:** `CHECK (end_date >= start_date)`, `CHECK (amount > 0)` y `EXCLUDE USING gist (equipment_id WITH =, daterange(start_date, end_date, '[]') WITH &&)`.
  - **Índice:** `(equipment_id, start_date, end_date)` para resolver la consulta de superposición por equipo y fechas.
- **Migración:** `V2__create_rental.sql`; crea la extensión `btree_gist` antes que la tabla `rental`.

## Clases por capa

### `rental.controller`

- `RentalController`: define `createRental` para `POST /api/v1/rentals`; recibe un `RentalRequest` marcado con `@Valid`, delega en `RentalService` y responde 201 con el `RentalResponse` devuelto por el service.

### `rental.service`

- `RentalService`: define `createRental` y coordina la transacción. Obtiene la tarifa con `CatalogApi`, calcula los días como `ChronoUnit.DAYS.between(startDate, endDate) + 1`, consulta superposiciones antes de guardar y lanza `OverlappingRentalException` si encuentra una. Elige la estrategia `daily` para menos de 7 días y `weekly` para 7 días o más, asigna el `PricingMode` correspondiente y persiste el alquiler sin modificar el estado del equipo.
- `PricingStrategy`: interfaz con el cálculo del importe a partir de la cantidad de días inclusivos y la tarifa diaria.
- `DailyPricing`: componente llamado `daily`; multiplica todos los días del alquiler por la tarifa diaria.
- `WeeklyPricing`: componente llamado `weekly`; cobra cada semana completa como 6 días de tarifa diaria y los días restantes por día. Por ejemplo, 10 días equivalen a `6 × tarifa + 3 × tarifa`.
- `RentalService` recibe las estrategias en un `Map<String, PricingStrategy>` y selecciona el bean por su nombre; no concentra las fórmulas de cobro en condicionales propios.

### `rental.repository`

- `RentalRepository`: extiende `JpaRepository<Rental, Long>` y declara `existsByEquipmentIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(Long equipmentId, LocalDate endDate, LocalDate startDate)`. La consulta representa `existente.inicio <= nueva.fin` y `existente.fin >= nueva.inicio`, por lo que dos alquileres que comparten el día de fin e inicio se consideran superpuestos.

### `rental.model`

- `Rental`: entidad JPA con `id`, `equipmentId`, `startDate`, `endDate`, `pricingMode` y `amount`; genera el id con `GenerationType.IDENTITY`, guarda las fechas como `LocalDate`, el importe como `BigDecimal` y el enum con `EnumType.STRING`. Mantiene el id escalar del equipo, sin una asociación JPA hacia `Equipment`.
- `PricingMode`: enum con `DAILY` y `WEEKLY`; representa la modalidad elegida por duración, no una modalidad enviada por el cliente.

### `rental.dto`

- `RentalRequest`: record con `equipmentId`, `startDate` y `endDate`. Valida los tres campos con `@NotNull` y la fecha de inicio con `@FutureOrPresent`. El método `isEndDateValid()`, anotado con `@AssertTrue`, valida el orden de las fechas: devuelve `true` si falta alguna fecha, porque ese caso lo valida `@NotNull`, o si la fecha de fin no es anterior a la de inicio. Admite que ambas sean el mismo día.
- `RentalResponse`: record con `id`, `equipmentId`, `startDate`, `endDate`, `pricingMode` y `amount`.

### `rental.mapper`

- `RentalMapper`: componente con `toEntity` y `toResponse`. `toEntity` recibe el request, el `PricingMode` y el importe ya calculados por el service; solo convierte datos y no decide duración, modalidad, importe ni disponibilidad.

### `rental.exception`

- `OverlappingRentalException`: extiende `BusinessRuleException` e informa `El equipo con id <id> ya está alquilado en fechas superpuestas`; el handler existente la convierte en 409.

### `catalog.api`

- `CatalogApi`: interfaz del rol que `rental` necesita del catálogo, con `findDailyRate(Long equipmentId)`. Devuelve la tarifa diaria del equipo existente o propaga `EquipmentNotFoundException`, sin exponer la entidad ni el repository del catálogo.

### `catalog.service`

- `EquipmentService`: se modifica para implementar `CatalogApi` y agregar `findDailyRate`, con transacción de solo lectura. Busca el equipo por id, devuelve su tarifa o lanza la `EquipmentNotFoundException` ya existente; sus endpoints y DTOs actuales no cambian.

## Alternativas

- **Decisión:** Obtener los datos del equipo desde la feature `rental`.
  - **Opción elegida:** `CatalogApi.findDailyRate`, implementado por `EquipmentService`, y un `equipmentId` escalar en `Rental`.
  - **Opciones descartadas:** Usar `EquipmentRepository` directamente, importar DTOs internos del catálogo o establecer una asociación JPA con `Equipment`.
  - **Motivo:** La interfaz expone únicamente la operación necesaria y conserva el límite entre features; el alquiler necesita la tarifa y la existencia del equipo, pero no modificar su catálogo ni su disponibilidad.
- **Decisión:** Calcular el importe diario y semanal.
  - **Opción elegida:** `PricingStrategy` con los beans `daily` y `weekly`, seleccionados por `RentalService` según la duración.
  - **Opciones descartadas:** Concentrar ambas fórmulas en el service o calcularlas en el mapper.
  - **Motivo:** La selección es una regla de negocio del service y cada estrategia encapsula una fórmula; el mapper queda limitado a convertir datos.
- **Decisión:** Controlar la superposición de alquileres en el service y en la base.
  - **Opción elegida:** La consulta del repository y la restricción de exclusión en PostgreSQL.
  - **Opciones descartadas:** Usar solo la consulta o solo la restricción.
  - **Motivo:** La consulta permite lanzar la excepción de negocio con su 409, y la restricción conserva la integridad cuando dos pedidos del mismo equipo llegan al mismo tiempo.
- **Decisión:** Validar el orden de las fechas.
  - **Opción elegida:** El método `isEndDateValid()` con `@AssertTrue` en `RentalRequest`.
  - **Opciones descartadas:** Una restricción de clase con su validador en `dto`, porque ArchUnit la rechaza, y validar el orden en el service.
  - **Motivo:** Es una validación de la entrada que responde 400 y queda dentro del record sin sumar clases.
