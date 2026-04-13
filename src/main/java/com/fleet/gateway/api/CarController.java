package com.fleet.gateway.api;

import com.fleet.gateway.dtos.CarRequest;
import com.fleet.gateway.dtos.CarResponse;
import com.fleet.gateway.service.CarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    @PostMapping
    public CompletableFuture<ResponseEntity<CarResponse>> createCar(@Valid @RequestBody CarRequest request) {
        return carService.createCar(request).thenApply(ResponseEntity::ok);
    }

    @GetMapping
    public CompletableFuture<ResponseEntity<List<CarResponse>>> getAllCars() {
        return carService.getAllCars().thenApply(ResponseEntity::ok);
    }

    @DeleteMapping("/{numberPlate}")
    public CompletableFuture<ResponseEntity<Void>> deleteCar(@PathVariable String numberPlate) {
        return carService.deleteCar(numberPlate).thenApply(v -> ResponseEntity.noContent().build());
    }
}
