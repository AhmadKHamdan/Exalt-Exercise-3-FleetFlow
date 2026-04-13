package com.fleet.gateway.dtos;

public record RentalOrderResponse(String orderId, String customerName, String licenseNumber, String carNumberPlate,
        String carBrand, String carModel, String region) {

}
