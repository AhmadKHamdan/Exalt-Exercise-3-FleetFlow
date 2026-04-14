package com.fleet.common.exception;

public class CarNotAvailableException extends RuntimeException {
    public CarNotAvailableException(String message) {
        super(message);
    }

    public static CarNotAvailableException forCar(String plate) {
        return new CarNotAvailableException("Car not available: " + plate);
    }
}