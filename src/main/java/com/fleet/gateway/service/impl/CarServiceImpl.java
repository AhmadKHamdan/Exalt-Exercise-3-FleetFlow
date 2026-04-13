package com.fleet.gateway.service.impl;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.aerospike.client.AerospikeException;
import com.aerospike.client.ResultCode;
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
        return carRepository.save(car).thenApply(v -> mapper.toResponse(car))
                .exceptionally(ex -> {
                    if (ex.getCause() instanceof AerospikeException ae
                            && ae.getResultCode() == ResultCode.KEY_EXISTS_ERROR) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                "Car with plate " + request.numberPlate() + " already exists");
                    }
                    throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");
                });
    }

    @Override
    public CompletableFuture<List<CarResponse>> getAllCars() {
        return carRepository.findAll()
                .thenApply(cars -> cars.stream().map(mapper::toResponse).toList());
    }

    @Override
    public CompletableFuture<Void> deleteCar(String carId) {
        return carRepository.deleteById(carId)
                .exceptionally(ex -> {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Car not found: " + carId);
                });
    }
}
