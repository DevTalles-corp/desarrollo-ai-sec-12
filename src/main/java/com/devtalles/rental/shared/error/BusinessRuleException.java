package com.devtalles.rental.shared.error;

public abstract class BusinessRuleException extends RuntimeException {

	protected BusinessRuleException(String message) {
		super(message);
	}
}
