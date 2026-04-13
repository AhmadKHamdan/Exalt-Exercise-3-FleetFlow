package com.fleet.gateway.dtos;

import jakarta.validation.constraints.NotBlank;

public record RentalOrderRequest(@NotBlank String customerName, @NotBlank String licenseNumber,
        @NotBlank String carNumberPlate, @NotBlank String region) {

}
