package com.devtalles.rental.rental.repository;

import com.devtalles.rental.rental.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalRepository extends JpaRepository<Rental, Long> {
}
