package com.fleet.gateway.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Car {

    private String numberPlate;
    private String brand;
    private String model;
    private String region;
    private boolean available;
}