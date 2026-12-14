---
id: rental
---

# Alquiler de equipos del catálogo

## Trazabilidad

| Requisito | Escenario | Test | Resultado |
| --- | --- | --- | --- |
| R1 | E1 | `RentalScenarioTests.rentingCatalogEquipmentByDayReturns201` | Pasa |
| R1 | E2 | `RentalScenarioTests.rentingEquipmentForTenDaysChargesWeeklyRateAndReturns201` | Pasa |
| R1 | E3 | `RentalScenarioTests.rentingEquipmentOnLastDayOfExistingRentalReturns409` | Pasa |
| R1 | E4 | `RentalScenarioTests.rentingEquipmentAfterExistingRentalReturns201` | Pasa |
| R1 | E5 | `RentalScenarioTests.rentingOtherEquipmentForSameDatesReturns201` | Pasa |
| R1 | E6 | `RentalScenarioTests.rentingMissingEquipmentReturns404` | Pasa |
| R1 | E7 | `RentalScenarioTests.rentingWithEndDateBeforeStartDateReturns400` | Pasa |

## Veredicto

Cumple la spec
