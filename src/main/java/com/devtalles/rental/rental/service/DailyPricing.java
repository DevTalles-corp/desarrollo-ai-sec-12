package com.devtalles.rental.rental.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component("daily")
public class DailyPricing implements PricingStrategy {

	@Override
	public BigDecimal calculate(BigDecimal dailyRate, long days) {
		return dailyRate.multiply(BigDecimal.valueOf(days));
	}
}
