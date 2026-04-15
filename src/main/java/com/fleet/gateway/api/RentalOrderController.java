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

import com.fleet.gateway.dtos.RentalOrderRequest;
import com.fleet.gateway.dtos.RentalOrderResponse;
import com.fleet.gateway.service.RentalOrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for managing rental orders
 * Exposes endpoints under /rental-orders
 */
@RestController
@RequestMapping("/rental-orders")
@RequiredArgsConstructor
public class RentalOrderController {

    private final RentalOrderService rentalOrderService;

    /**
     * Creates and stores a new rental order
     *
     * @param request the rental data including customer, license, and car
     * @return 200 with the created RentalOrderResponse
     */
    @PostMapping
    public CompletableFuture<ResponseEntity<RentalOrderResponse>> createOrder(
            @Valid @RequestBody RentalOrderRequest request) {
        return rentalOrderService.createOrder(request).thenApplyAsync(ResponseEntity::ok);
    }

    /**
     * Returns all rental orders
     *
     * @return 200 with a list of RentalOrderResponses
     */
    @GetMapping
    public CompletableFuture<ResponseEntity<List<RentalOrderResponse>>> getAllRentalOrders() {
        return rentalOrderService.getAllOrders().thenApplyAsync(ResponseEntity::ok);
    }

    /**
     * Returns a single rental order by its ID
     *
     * @param id the order ID
     * @return 200 with the matching RentalOrderResponse
     */
    @GetMapping("/{id}")
    public CompletableFuture<ResponseEntity<RentalOrderResponse>> getOrderById(@PathVariable String id) {
        return rentalOrderService.getOrderById(id).thenApplyAsync(ResponseEntity::ok);
    }

    /**
     * Cancels a rental order and marks the car as available again
     *
     * @param id the order ID to cancel
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public CompletableFuture<ResponseEntity<Void>> deleteOrder(@PathVariable String id) {
        return rentalOrderService.deleteOrder(id).thenApplyAsync(v -> ResponseEntity.noContent().build());
    }
}
