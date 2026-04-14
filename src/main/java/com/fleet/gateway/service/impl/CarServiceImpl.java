package com.fleet.gateway.service.impl;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.stereotype.Service;

import com.fleet.gateway.dtos.CarRequest;
import com.fleet.gateway.dtos.CarResponse;
import com.fleet.gateway.mapper.CarMapper;
import com.fleet.gateway.model.Car;
import com.fleet.gateway.repository.CarRepository;
import com.fleet.gateway.service.CarService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;
    private final CarMapper mapper;

    @Override
    public CompletableFuture<CarResponse> createCar(CarRequest request) {
        Car car = new Car(request.numberPlate(), request.brand(), request.model(), true);
        return carRepository.save(car).thenApplyAsync(v -> mapper.toResponse(car));
    }

    @Override
    public CompletableFuture<List<CarResponse>> getAllCars() {
        return carRepository.findAll().thenApplyAsync(cars -> cars.stream().map(mapper::toResponse).toList());
    }

    @Override
    public CompletableFuture<Void> deleteCar(String carId) {
        return carRepository.deleteById(carId);
    }
}
