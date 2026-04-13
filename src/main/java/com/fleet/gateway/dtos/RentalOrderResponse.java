package com.fleet.gateway.dtos;

import java.time.LocalDate;

public record RentalOrderResponse(String orderId, String customerName, LocalDate customerDateOfBirth,
        String licenseNumber, String carNumberPlate, String carBrand, String carModel, String region) {

}
