package com.fleet.gateway.api;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fleet.gateway.dtos.CarRequest;
import com.fleet.gateway.dtos.CarResponse;
import com.fleet.gateway.service.CarService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for managing cars
 * Exposes endpoints under /cars
 */
@RestController
@RequestMapping("/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    @PostMapping
    public CompletableFuture<ResponseEntity<CarResponse>> createCar(@Valid @RequestBody CarRequest request) {
        return carService.createCar(request).thenApplyAsync(ResponseEntity::ok);
    }

    @GetMapping
    public CompletableFuture<ResponseEntity<List<CarResponse>>> getAllCars() {
        return carService.getAllCars().thenApplyAsync(ResponseEntity::ok);
    }

    @DeleteMapping("/{numberPlate}")
    public CompletableFuture<ResponseEntity<Void>> deleteCar(@PathVariable String numberPlate) {
        return carService.deleteCar(numberPlate).thenApplyAsync(v -> ResponseEntity.noContent().build());
    }
}
