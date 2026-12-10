package com.coolbookingsystem.cbsapiservice.common;

/**
 * One entry of the {@code errors} extension on a validation problem. A null field
 * means the message applies to the request as a whole.
 */
public record FieldViolation(String field, String message) {
}
