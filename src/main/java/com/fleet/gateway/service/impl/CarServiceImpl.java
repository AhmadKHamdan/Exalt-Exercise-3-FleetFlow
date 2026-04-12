package com.fleet.gateway.service.impl;

import com.aerospike.client.AerospikeException;
import com.aerospike.client.ResultCode;
import com.fleet.common.dtos.CarRequest;
import com.fleet.common.dtos.CarResponse;
import com.fleet.gateway.model.Car;
import com.fleet.gateway.repository.CarRepository;
import com.fleet.gateway.service.CarService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;

    @Override
    public CompletableFuture<CarResponse> createCar(CarRequest request) {
        Car car = new Car(request.numberPlate(), request.brand(), request.model(), true);
        return carRepository.save(car)
                .thenApply(
                        v -> new CarResponse(car.getNumberPlate(), car.getBrand(), car.getModel(), car.isAvailable()))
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
                .thenApply(cars -> cars.stream().map(
                        car -> new CarResponse(car.getNumberPlate(), car.getBrand(), car.getModel(), car.isAvailable()))
                        .toList());
    }

    @Override
    public CompletableFuture<Void> deleteCar(String carId) {
        return carRepository.deleteById(carId);
    }
}
