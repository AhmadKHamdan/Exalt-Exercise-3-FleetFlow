package com.fleet.common.dtos;

import jakarta.validation.constraints.NotBlank;

public record CarRequest(@NotBlank String numberPlate, @NotBlank String brand, @NotBlank String model,
                         @NotBlank String region) {

}
