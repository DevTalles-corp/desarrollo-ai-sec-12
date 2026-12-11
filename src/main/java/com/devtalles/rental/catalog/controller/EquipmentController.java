package com.devtalles.rental.catalog.controller;

import com.devtalles.rental.catalog.dto.EquipmentRequest;
import com.devtalles.rental.catalog.dto.EquipmentResponse;
import com.devtalles.rental.catalog.service.EquipmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/equipment")
public class EquipmentController {

	private final EquipmentService equipmentService;

	public EquipmentController(EquipmentService equipmentService) {
		this.equipmentService = equipmentService;
	}

	@PostMapping
	public ResponseEntity<EquipmentResponse> createEquipment(@Valid @RequestBody EquipmentRequest request) {
		EquipmentResponse response = equipmentService.createEquipment(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping
	public List<EquipmentResponse> listEquipments() {
		return equipmentService.listEquipments();
	}

	@GetMapping("/{id}")
	public EquipmentResponse getEquipmentById(@PathVariable Long id) {
		return equipmentService.findEquipment(id);
	}
}
