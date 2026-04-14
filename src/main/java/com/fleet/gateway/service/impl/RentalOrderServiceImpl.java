package com.fleet.gateway.service.impl;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.springframework.stereotype.Service;

import com.fleet.common.exception.CarNotAvailableException;
import com.fleet.common.exception.LicenseValidationException;
import com.fleet.gateway.client.MinistrySOAPClient;
import com.fleet.gateway.dtos.RentalOrderRequest;
import com.fleet.gateway.dtos.RentalOrderResponse;
import com.fleet.gateway.kafka.RentalOrderEventPublisher;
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
    private final RentalOrderEventPublisher eventPublisher;

    @Override
    public CompletableFuture<RentalOrderResponse> createOrder(RentalOrderRequest request) {
        return carRepository.findById(request.carNumberPlate())
                .thenCompose(car -> {
                    if (!car.isAvailable()) {
                        throw CarNotAvailableException.forCar(request.carNumberPlate());
                    }

                    if (!car.isAvailable()) {
                        throw CarNotAvailableException.forCar(request.carNumberPlate());
                    }

                    ValidateLicenseRequest licenseRequest = new ValidateLicenseRequest();
                    licenseRequest.setHolderName(request.customerName());
                    licenseRequest.setLicenseNumber(request.licenseNumber());

                    ValidateLicenseResponse validation = ministrySOAPClient.validateLicense(licenseRequest);

                    if (!validation.isValid()) {
                        throw LicenseValidationException.invalid(validation.getReason());
                    }

                    RentalOrder order = new RentalOrder(UUID.randomUUID().toString(), request.customerName(),
                            request.licenseNumber(), car.getNumberPlate(), car.getBrand(), car.getModel());

                    return rentalOrderRepository.save(order)
                            .thenCompose(savedOrder -> carRepository.setAvailable(car.getNumberPlate(), false)
                                    .thenApply(v -> {
                                        eventPublisher.publishCreated(order.getOrderId());
                                        return savedOrder;
                                    }).thenApply(mapper::toResponse));
                });
    }

    @Override
    public CompletableFuture<RentalOrderResponse> getOrderById(String orderId) {
        return rentalOrderRepository.findById(orderId).thenApply(mapper::toResponse);
    }

    @Override
    public CompletableFuture<List<RentalOrderResponse>> getAllOrders() {
        return rentalOrderRepository.findAll().thenApply(orders -> orders.stream().map(mapper::toResponse).toList());
    }

    @Override
    public CompletableFuture<Void> deleteOrder(String orderId) {
        return getOrderById(orderId)
                .thenCompose(order -> carRepository.setAvailable(order.carNumberPlate(), true)
                        .thenCompose(v -> rentalOrderRepository.deleteById(orderId)
                                .thenApply(v2 -> {
                                    eventPublisher.publishDeleted(order.orderId());
                                    return null;
                                })));
    }
}
