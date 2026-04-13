package com.fleet.ministry.dtos;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LicenseRequest(@NotBlank String licenseNumber, @NotBlank String holderName,
        @NotNull LocalDate dateOfBirth, @NotBlank String nationalId, @NotNull LocalDate expiryDate) {

}
