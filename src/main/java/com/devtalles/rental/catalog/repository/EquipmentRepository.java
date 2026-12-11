package com.devtalles.rental.catalog.repository;

import com.devtalles.rental.catalog.model.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

	boolean existsBySerial(String serial);

	List<Equipment> findAllByOrderByIdAsc();
}
