package com.fleet.ministry.model;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class License {

    private String licenseNumber;
    private String holderName;
    private LocalDate dateOfBirth;
    private String nationalId;
    private LocalDate expiryDate;
}
