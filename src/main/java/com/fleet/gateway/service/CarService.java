package com.fleet.gateway.service;

import com.fleet.common.dtos.CarRequest;
import com.fleet.common.dtos.CarResponse;

import java.util.List;

public interface CarService {

    CarResponse CreateCar(CarRequest request);

    List<CarResponse> getAllCars();

    void DeleteCar(Long carId);
}
