package com.fleet.gateway.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.fleet.gateway.dtos.RentalOrderRequest;
import com.fleet.gateway.dtos.RentalOrderResponse;

/**
 * Defines rental order business operations
 */
public interface RentalOrderService {

    /**
     * Creates a rental after checking car availability and validating the license
     * via SOAP
     *
     * @param request the customer, license, and car details
     * @return the created order as a response DTO
     */
    CompletableFuture<RentalOrderResponse> createOrder(RentalOrderRequest request);

    /**
     * @param id the order ID to look up
     * @return the matching order
     */
    CompletableFuture<RentalOrderResponse> getOrderById(String id);

    /**
     * @return all rental orders in the database
     */
    CompletableFuture<List<RentalOrderResponse>> getAllOrders();

    /**
     * Cancels an order and frees the car
     *
     * @param id the order ID to cancel
     */
    CompletableFuture<Void> deleteOrder(String id);
}
