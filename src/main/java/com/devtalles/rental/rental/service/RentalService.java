package com.devtalles.rental.rental.service;

import com.devtalles.rental.catalog.api.CatalogApi;
import com.devtalles.rental.rental.dto.RentalRequest;
import com.devtalles.rental.rental.dto.RentalResponse;
import com.devtalles.rental.rental.mapper.RentalMapper;
import com.devtalles.rental.rental.model.PricingMode;
import com.devtalles.rental.rental.model.Rental;
import com.devtalles.rental.rental.repository.RentalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Service
public class RentalService {

	private static final String DAILY_PRICING = "daily";
	private static final long INCLUSIVE_DAY_OFFSET = 1L;

	private final CatalogApi catalogApi;
	private final RentalRepository rentalRepository;
	private final RentalMapper rentalMapper;
	private final Map<String, PricingStrategy> pricingStrategies;

	public RentalService(
		CatalogApi catalogApi,
		RentalRepository rentalRepository,
		RentalMapper rentalMapper,
		Map<String, PricingStrategy> pricingStrategies
	) {
		this.catalogApi = catalogApi;
		this.rentalRepository = rentalRepository;
		this.rentalMapper = rentalMapper;
		this.pricingStrategies = pricingStrategies;
	}

	@Transactional
	public RentalResponse createRental(RentalRequest request) {
		BigDecimal dailyRate = catalogApi.findDailyRate(request.equipmentId()).dailyRate();
		long days = ChronoUnit.DAYS.between(request.startDate(), request.endDate()) + INCLUSIVE_DAY_OFFSET;
		PricingStrategy pricingStrategy = pricingStrategies.get(DAILY_PRICING);
		BigDecimal amount = pricingStrategy.calculate(dailyRate, days);
		Rental rental = rentalMapper.toEntity(request, PricingMode.DAILY, amount);
		Rental savedRental = rentalRepository.save(rental);
		return rentalMapper.toResponse(savedRental);
	}
}
