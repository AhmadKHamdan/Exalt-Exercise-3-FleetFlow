package com.fleet.common.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException forLicense(String licenseNumber) {
        return new NotFoundException("License not found: " + licenseNumber);
    }

    public static NotFoundException forCar(String plateNumber) {
        return new NotFoundException("Car not found: " + plateNumber);
    }

    public static NotFoundException forOrder(String orderId) {
        return new NotFoundException("Rental order not found: " + orderId);
    }
}