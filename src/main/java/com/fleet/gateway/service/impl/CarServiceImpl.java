package com.fleet.gateway.service.impl;

import com.fleet.common.dtos.CarRequest;
import com.fleet.common.dtos.CarResponse;
import com.fleet.gateway.model.Car;
import com.fleet.gateway.repository.CarRepository;
import com.fleet.gateway.service.CarService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;

    @Override
    public CompletableFuture<CarResponse> createCar(CarRequest request) {
        Car car = new Car(request.numberPlate(), request.brand(), request.model(), request.region(), true);
        return carRepository.save(car).thenApply(v -> new CarResponse(car.getNumberPlate(), car.getBrand(), car.getModel(), car.getRegion(), car.isAvailable()));
    }

    @Override
    public List<CarResponse> getAllCars() {
        return List.of();
    }

    @Override
    public void DeleteCar(Long carId) {

    }
}
