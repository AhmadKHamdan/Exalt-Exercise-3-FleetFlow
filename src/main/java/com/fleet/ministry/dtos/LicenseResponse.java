package com.fleet.ministry.dtos;

import java.time.LocalDate;

public record LicenseResponse(String licenseNumber, String holderName, LocalDate dateOfBirth, String nationalId,
        LocalDate expiryDate) {

}
