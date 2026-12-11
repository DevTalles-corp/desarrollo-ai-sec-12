package com.devtalles.rental.catalog.exception;

import com.devtalles.rental.shared.error.NotFoundException;

public class EquipmentNotFoundException extends NotFoundException {

	public EquipmentNotFoundException(Long id) {
		super("No existe el equipo con id " + id);
	}
}
