package com.fleet.gateway.dtos;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RentalOrderRequest(@NotBlank String customerName, @NotNull LocalDate customerDateOfBirth,
        @NotBlank String licenseNumber, @NotBlank String carNumberPlate, @NotBlank String region) {

}
