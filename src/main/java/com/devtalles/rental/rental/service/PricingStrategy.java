package com.devtalles.rental.rental.service;

import java.math.BigDecimal;

public interface PricingStrategy {

	BigDecimal calculate(BigDecimal dailyRate, long days);
}
