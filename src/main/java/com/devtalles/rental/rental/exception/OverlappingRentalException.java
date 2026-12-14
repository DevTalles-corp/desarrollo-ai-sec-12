package com.devtalles.rental.rental.exception;

import com.devtalles.rental.shared.error.BusinessRuleException;

public class OverlappingRentalException extends BusinessRuleException {

	public OverlappingRentalException(Long equipmentId) {
		super("El equipo con id " + equipmentId + " ya está alquilado en fechas superpuestas");
	}
}
