package com.fleet.gateway.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.fleet.gateway.dtos.CarRequest;
import com.fleet.gateway.dtos.CarResponse;

/**
 * Defines car management operations
 */
public interface CarService {

    /**
     * @param request the car data to save
     * @return the saved car as a response DTO
     */
    CompletableFuture<CarResponse> createCar(CarRequest request);

    /**
     * @return all cars in the fleet
     */
    CompletableFuture<List<CarResponse>> getAllCars();

    /**
     * @param carId the plate number of the car to remove
     */
    CompletableFuture<Void> deleteCar(String carId);
}
