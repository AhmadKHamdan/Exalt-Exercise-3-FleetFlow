package com.fleet.gateway.model;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RentalOrder {

    private String orderId;
    private String customerName;
    private LocalDate customerDateOfBirth;
    private String licenseNumber;
    private String carNumberPlate;
    private String carBrand;
    private String carModel;
    private String region;
}