package com.devtalles.rental.rental.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component("weekly")
public class WeeklyPricing implements PricingStrategy {

	private static final long DAYS_PER_WEEK = 7L;
	private static final long CHARGED_DAYS_PER_WEEK = 6L;

	@Override
	public BigDecimal calculate(BigDecimal dailyRate, long days) {
		long completeWeeks = days / DAYS_PER_WEEK;
		long remainingDays = days % DAYS_PER_WEEK;
		long chargedDays = completeWeeks * CHARGED_DAYS_PER_WEEK + remainingDays;
		return dailyRate.multiply(BigDecimal.valueOf(chargedDays));
	}
}
