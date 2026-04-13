package com.fleet.gateway.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.fleet.gateway.dtos.RentalOrderRequest;
import com.fleet.gateway.dtos.RentalOrderResponse;

public interface RentalOrderService {

    CompletableFuture<RentalOrderResponse> createOrder(RentalOrderRequest request);

    CompletableFuture<RentalOrderResponse> getOrderById(String id);

    CompletableFuture<List<RentalOrderResponse>> getAllOrders();

    CompletableFuture<Void> deleteOrder(String id);
}
