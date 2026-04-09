package com.fleet.gateway.service.impl;

import com.fleet.common.dtos.CarRequest;
import com.fleet.common.dtos.CarResponse;
import com.fleet.gateway.service.CarService;

import java.util.List;

public class CarServiceImpl implements CarService {

    @Override
    public CarResponse CreateCar(CarRequest request) {
        return null;
    }

    @Override
    public List<CarResponse> getAllCars() {
        return List.of();
    }

    @Override
    public void DeleteCar(Long carId) {

    }
}
