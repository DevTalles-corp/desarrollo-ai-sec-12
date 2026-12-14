---
id: rental
---

# Alquiler de equipos del catálogo

## Sesiones

<!-- Una entrada por cada sesión de /apply, en el orden en que pasaron, también cuando la tarea sale bien; la escribe el agente al terminar la sesión. La entrada cuenta cómo terminó la sesión, con su evidencia; si la tarea está hecha, lo dice solo la casilla de tasks.md. La sesión siguiente lee la última entrada antes de empezar. La línea Bloqueo va solo si la tarea se trabó; la sesión que retoma la tarea escribe una entrada nueva con el mismo id. -->
### T1
- Hizo: Implementó el alta de alquileres por día con validaciones, consulta al catálogo, persistencia y los escenarios E1, E6 y E7.
- Evidencia: `./scripts/verify.sh` terminó con `BUILD SUCCESS`: 29 tests, 0 fallos, 0 errores y 0 omitidos.
### T2
- Hizo: Implementó el cobro semanal con séptimo día gratis por semana completa, la selección de tarifa según la duración y el escenario E2.
- Evidencia: `./scripts/verify.sh` terminó con `BUILD SUCCESS`: 30 tests, 0 fallos, 0 errores y 0 omitidos.
### T3
- Hizo: Implementó el control de alquileres superpuestos por equipo con fechas inclusivas, la respuesta 409 y los escenarios E3, E4 y E5.
- Evidencia: `./scripts/verify.sh` terminó con `BUILD SUCCESS`: 33 tests, 0 fallos, 0 errores y 0 omitidos.
