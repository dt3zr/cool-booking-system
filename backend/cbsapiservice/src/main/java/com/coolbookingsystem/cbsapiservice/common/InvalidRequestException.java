package com.coolbookingsystem.cbsapiservice.common;

import java.util.List;

/**
 * A request that fails validation outside Bean Validation. Rendered as a 400 with
 * the same {@code errors} extension.
 */
public class InvalidRequestException extends RuntimeException {

	private final transient List<FieldViolation> errors;

	public InvalidRequestException(List<FieldViolation> errors) {
		super("Some fields are invalid.");
		this.errors = List.copyOf(errors);
	}

	List<FieldViolation> errors() {
		return errors;
	}

}
