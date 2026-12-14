package com.devtalles.rental.catalog.api;

import java.math.BigDecimal;

public record EquipmentSummary(
	Long id,
	BigDecimal dailyRate
) {
}
