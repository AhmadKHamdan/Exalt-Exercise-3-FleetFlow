package com.fleet.gateway.mapper;

import org.springframework.stereotype.Component;

import com.fleet.gateway.dtos.CarResponse;
import com.fleet.gateway.model.Car;

@Component
public class CarMapper {
    public CarResponse toResponse(Car car) {
        return new CarResponse(car.getNumberPlate(), car.getBrand(), car.getModel(), car.isAvailable());
    }
}