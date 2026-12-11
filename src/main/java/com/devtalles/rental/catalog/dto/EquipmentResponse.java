package com.devtalles.rental.catalog.dto;

import com.devtalles.rental.catalog.model.EquipmentStatus;

import java.math.BigDecimal;

public record EquipmentResponse(
	Long id,
	String name,
	String serial,
	BigDecimal dailyRate,
	EquipmentStatus status
) {
}
