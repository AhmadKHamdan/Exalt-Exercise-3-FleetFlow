package com.fleet.ministry.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class License {

    private String licenseNumber;
    private String holderName;
    private LocalDate dateOfBirth;
    private String nationalId;
    private LocalDate expiryDate;
    private boolean valid;
}
