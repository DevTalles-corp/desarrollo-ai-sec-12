package com.devtalles.rental.rental.repository;

import com.devtalles.rental.rental.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface RentalRepository extends JpaRepository<Rental, Long> {

	boolean existsByEquipmentIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
		Long equipmentId,
		LocalDate endDate,
		LocalDate startDate
	);
}
