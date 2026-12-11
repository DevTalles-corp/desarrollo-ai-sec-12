package com.devtalles.rental.catalog.exception;

import com.devtalles.rental.shared.error.BusinessRuleException;

public class DuplicateEquipmentSerialException extends BusinessRuleException {

	public DuplicateEquipmentSerialException(String serial) {
		super("Ya existe un equipo con el número de serie " + serial);
	}
}
