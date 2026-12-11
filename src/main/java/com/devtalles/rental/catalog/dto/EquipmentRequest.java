package com.devtalles.rental.catalog.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record EquipmentRequest(
	@NotBlank(message = "no debe estar vacío")
	@Size(max = 100, message = "no debe superar los 100 caracteres")
	String name,

	@NotBlank(message = "no debe estar vacío")
	@Size(max = 50, message = "no debe superar los 50 caracteres")
	String serial,

	@NotNull(message = "no debe ser nula")
	@DecimalMin(value = "0.0", inclusive = false, message = "debe ser mayor que cero")
	@Digits(integer = 17, fraction = 2, message = "debe tener como máximo 17 dígitos enteros y 2 decimales")
	BigDecimal dailyRate
) {
}
