package com.fleet.gateway.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RentalOrder {

    private String orderId;
    private String customerName;
    private LocalDate customerDateOfBirth;
    private String licenseNumber;
    private String carId;
    private String region;
    private String status;
}