package com.fleet.gateway.service;

import com.fleet.common.dtos.RentalOrderRequest;
import com.fleet.common.dtos.RentalOrderResponse;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public interface RentalOrderService {

    CompletableFuture<RentalOrderResponse> createOrder(RentalOrderRequest request);

    CompletableFuture<Optional<RentalOrderResponse>> getRentalById(String id);

    CompletableFuture<List<RentalOrderResponse>> getAllOrders();

    CompletableFuture<Void> deleteRental(String id);
}
