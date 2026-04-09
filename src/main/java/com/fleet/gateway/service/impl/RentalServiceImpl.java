package com.fleet.gateway.service.impl;

import com.fleet.common.dtos.RentalRequest;
import com.fleet.common.dtos.RentalResponse;
import com.fleet.gateway.service.RentalService;

import java.util.List;
import java.util.Optional;

public class RentalServiceImpl implements RentalService {

    @Override
    public RentalResponse createRental(RentalRequest request) {
        return null;
    }

    @Override
    public Optional<RentalResponse> getRentalById(Long id) {
        return Optional.empty();
    }

    @Override
    public List<RentalResponse> getAllRentals() {
        return List.of();
    }

    @Override
    public void deleteRental(Long id) {

    }
}
