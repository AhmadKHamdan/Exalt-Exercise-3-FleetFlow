package com.fleet.gateway.service;

import com.fleet.common.dtos.CarRequest;
import com.fleet.common.dtos.CarResponse;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface CarService {

    CompletableFuture<CarResponse> createCar(CarRequest request);

    CompletableFuture<List<CarResponse>> getAllCars();

    CompletableFuture<Void> deleteCar(String carId);
}
