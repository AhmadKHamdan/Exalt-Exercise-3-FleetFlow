package com.fleet.gateway.service.impl;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fleet.gateway.client.MinistrySOAPClient;
import com.fleet.gateway.dtos.RentalOrderRequest;
import com.fleet.gateway.dtos.RentalOrderResponse;
import com.fleet.gateway.mapper.RentalOrderMapper;
import com.fleet.gateway.model.RentalOrder;
import com.fleet.gateway.repository.CarRepository;
import com.fleet.gateway.repository.RentalOrderRepository;
import com.fleet.gateway.service.RentalOrderService;
import com.fleet.ministry.generated.ValidateLicenseRequest;
import com.fleet.ministry.generated.ValidateLicenseResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RentalOrderServiceImpl implements RentalOrderService {

    private final CarRepository carRepository;
    private final RentalOrderRepository rentalOrderRepository;
    private final RentalOrderMapper mapper;
    private final MinistrySOAPClient ministrySOAPClient;

    @Override
    public CompletableFuture<RentalOrderResponse> createOrder(RentalOrderRequest request) {
        return carRepository.findById(request.carNumberPlate())
                .thenCompose(car -> {
                    if (car == null) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Car not found: " + request.carNumberPlate());
                    }
                    if (!car.isAvailable()) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                "Car is not available: " + request.carNumberPlate());
                    }
                    ValidateLicenseRequest licenseRequest = new ValidateLicenseRequest();
                    licenseRequest.setHolderName(request.customerName());
                    licenseRequest.setLicenseNumber(request.licenseNumber());
                    ValidateLicenseResponse validation = ministrySOAPClient.validateLicense(licenseRequest);

                    if (!validation.isValid()) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "License invalid: " + validation.getReason());
                    }

                    RentalOrder order = new RentalOrder(UUID.randomUUID().toString(), request.customerName(),
                            request.licenseNumber(), car.getNumberPlate(), car.getBrand(), car.getModel(),
                            request.region());

                    return rentalOrderRepository.save(order).thenCompose(savedOrder -> carRepository
                            .setAvailable(car.getNumberPlate(), false).thenApply(v -> mapper.toResponse(savedOrder)));
                });
    }

    @Override
    public CompletableFuture<RentalOrderResponse> getOrderById(String orderId) {
        return rentalOrderRepository.findById(orderId)
                .thenApply(order -> {
                    if (order == null)
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + orderId);
                    return mapper.toResponse(order);
                });
    }

    @Override
    public CompletableFuture<List<RentalOrderResponse>> getAllOrders() {
        return rentalOrderRepository.findAll().thenApply(orders -> orders.stream().map(mapper::toResponse).toList());
    }

    @Override
    public CompletableFuture<Void> deleteOrder(String orderId) {
        return rentalOrderRepository.deleteById(orderId)
                .exceptionally(ex -> {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + orderId);
                });
    }
}
