package com.devtalles.rental.rental.service;

import com.devtalles.rental.catalog.api.CatalogApi;
import com.devtalles.rental.rental.dto.RentalRequest;
import com.devtalles.rental.rental.dto.RentalResponse;
import com.devtalles.rental.rental.exception.OverlappingRentalException;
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
	private static final String WEEKLY_PRICING = "weekly";
	private static final long MINIMUM_WEEKLY_RENTAL_DAYS = 7L;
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
		validateNoOverlappingRentals(request);
		long days = ChronoUnit.DAYS.between(request.startDate(), request.endDate()) + INCLUSIVE_DAY_OFFSET;
		PricingMode pricingMode = selectPricingMode(days);
		PricingStrategy pricingStrategy = pricingStrategies.get(selectPricingStrategyName(pricingMode));
		BigDecimal amount = pricingStrategy.calculate(dailyRate, days);
		Rental rental = rentalMapper.toEntity(request, pricingMode, amount);
		Rental savedRental = rentalRepository.save(rental);
		return rentalMapper.toResponse(savedRental);
	}

	private void validateNoOverlappingRentals(RentalRequest request) {
		boolean hasOverlappingRental = rentalRepository
			.existsByEquipmentIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
				request.equipmentId(),
				request.endDate(),
				request.startDate()
			);
		if (hasOverlappingRental) {
			throw new OverlappingRentalException(request.equipmentId());
		}
	}

	private PricingMode selectPricingMode(long days) {
		return days >= MINIMUM_WEEKLY_RENTAL_DAYS ? PricingMode.WEEKLY : PricingMode.DAILY;
	}

	private String selectPricingStrategyName(PricingMode pricingMode) {
		return pricingMode == PricingMode.WEEKLY ? WEEKLY_PRICING : DAILY_PRICING;
	}
}
