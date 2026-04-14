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

@RestController
@RequestMapping("/rental-orders")
@RequiredArgsConstructor
public class RentalOrderController {

    private final RentalOrderService rentalOrderService;

    @PostMapping
    public CompletableFuture<ResponseEntity<RentalOrderResponse>> createOrder(
            @Valid @RequestBody RentalOrderRequest request) {
        return rentalOrderService.createOrder(request).thenApplyAsync(ResponseEntity::ok);
    }

    @GetMapping
    public CompletableFuture<ResponseEntity<List<RentalOrderResponse>>> getAllRentalOrders() {
        return rentalOrderService.getAllOrders().thenApplyAsync(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public CompletableFuture<ResponseEntity<RentalOrderResponse>> getOrderById(@PathVariable String id) {
        return rentalOrderService.getOrderById(id).thenApplyAsync(ResponseEntity::ok);
    }

    @DeleteMapping("/{id}")
    public CompletableFuture<ResponseEntity<Void>> deleteOrder(@PathVariable String id) {
        return rentalOrderService.deleteOrder(id).thenApplyAsync(v -> ResponseEntity.noContent().build());
    }
}
