package com.devtalles.rental.catalog.service;

import com.devtalles.rental.catalog.dto.EquipmentRequest;
import com.devtalles.rental.catalog.dto.EquipmentResponse;
import com.devtalles.rental.catalog.exception.DuplicateEquipmentSerialException;
import com.devtalles.rental.catalog.exception.EquipmentNotFoundException;
import com.devtalles.rental.catalog.mapper.EquipmentMapper;
import com.devtalles.rental.catalog.model.Equipment;
import com.devtalles.rental.catalog.model.EquipmentStatus;
import com.devtalles.rental.catalog.repository.EquipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentService {

	private final EquipmentRepository equipmentRepository;
	private final EquipmentMapper equipmentMapper;

	public EquipmentService(EquipmentRepository equipmentRepository, EquipmentMapper equipmentMapper) {
		this.equipmentRepository = equipmentRepository;
		this.equipmentMapper = equipmentMapper;
	}

	@Transactional
	public EquipmentResponse createEquipment(EquipmentRequest request) {
		if (equipmentRepository.existsBySerial(request.serial())) {
			throw new DuplicateEquipmentSerialException(request.serial());
		}

		Equipment equipment = equipmentMapper.toEntity(request);
		equipment.setStatus(EquipmentStatus.AVAILABLE);
		Equipment savedEquipment = equipmentRepository.save(equipment);
		return equipmentMapper.toResponse(savedEquipment);
	}

	@Transactional(readOnly = true)
	public List<EquipmentResponse> listEquipments() {
		return equipmentRepository.findAllByOrderByIdAsc().stream()
			.map(equipmentMapper::toResponse)
			.toList();
	}

	@Transactional(readOnly = true)
	public EquipmentResponse findEquipment(Long id) {
		return equipmentRepository.findById(id)
			.map(equipmentMapper::toResponse)
			.orElseThrow(() -> new EquipmentNotFoundException(id));
	}
}
