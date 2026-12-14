package com.devtalles.rental.rental.controller;

import com.devtalles.rental.rental.dto.RentalRequest;
import com.devtalles.rental.rental.dto.RentalResponse;
import com.devtalles.rental.rental.service.RentalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/rentals")
public class RentalController {

	private final RentalService rentalService;

	public RentalController(RentalService rentalService) {
		this.rentalService = rentalService;
	}

	@PostMapping
	public ResponseEntity<RentalResponse> createRental(@Valid @RequestBody RentalRequest request) {
		RentalResponse response = rentalService.createRental(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
}
