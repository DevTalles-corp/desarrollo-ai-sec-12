package com.devtalles.rental.catalog.repository;

import com.devtalles.rental.catalog.model.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

	boolean existsBySerial(String serial);
}
