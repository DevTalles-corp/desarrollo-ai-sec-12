---
id: catalog
---

# Catálogo de equipos para alquilar

## Trazabilidad

| Requisito | Escenario | Test | Resultado |
| --- | --- | --- | --- |
| R1 | E1 | EquipmentScenarioTests.creatingEquipmentReturns201 | Pasa |
| R1 | E2 | EquipmentScenarioTests.creatingEquipmentWithDuplicateSerialReturns409 | Pasa |
| R2 | E3 | EquipmentScenarioTests.listingEquipmentReturns200OrderedById | Pasa |
| R2 | E4 | EquipmentScenarioTests.listingEmptyCatalogReturns200WithEmptyList | Pasa |
| R3 | E5 | EquipmentScenarioTests.findingExistingEquipmentReturns200 | Pasa |
| R3 | E6 | EquipmentScenarioTests.findingMissingEquipmentReturns404 | Pasa |
| R1 | E7 | EquipmentScenarioTests.creatingEquipmentWithoutNameReturns400 | Pasa |
| R1 | E8 | EquipmentScenarioTests.creatingEquipmentWithZeroDailyRateReturns400 | Pasa |

## Veredicto

Cumple la spec
