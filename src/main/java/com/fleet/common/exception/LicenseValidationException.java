package com.fleet.common.exception;

public class LicenseValidationException extends RuntimeException {

    public LicenseValidationException(String message) {
        super(message);
    }

    public static LicenseValidationException invalid(String reason) {
        return new LicenseValidationException("License validation failed: " + reason);
    }
}