package com.devtalles.rental.catalog.mapper;

import com.devtalles.rental.catalog.api.EquipmentSummary;
import com.devtalles.rental.catalog.dto.EquipmentRequest;
import com.devtalles.rental.catalog.dto.EquipmentResponse;
import com.devtalles.rental.catalog.model.Equipment;
import org.springframework.stereotype.Component;

@Component
public class EquipmentMapper {

	public Equipment toEntity(EquipmentRequest request) {
		Equipment equipment = new Equipment();
		equipment.setName(request.name());
		equipment.setSerial(request.serial());
		equipment.setDailyRate(request.dailyRate());
		return equipment;
	}

	public EquipmentResponse toResponse(Equipment equipment) {
		return new EquipmentResponse(
			equipment.getId(),
			equipment.getName(),
			equipment.getSerial(),
			equipment.getDailyRate(),
			equipment.getStatus()
		);
	}

	public EquipmentSummary toSummary(Equipment equipment) {
		return new EquipmentSummary(
			equipment.getId(),
			equipment.getDailyRate()
		);
	}
}
