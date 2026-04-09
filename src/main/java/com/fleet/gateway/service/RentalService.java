package com.fleet.gateway.service;

import com.fleet.common.dtos.RentalRequest;
import com.fleet.common.dtos.RentalResponse;

import java.util.List;
import java.util.Optional;

public interface RentalService {

    RentalResponse createRental(RentalRequest request);

    Optional<RentalResponse> getRentalById(Long id);

    List<RentalResponse> getAllRentals();

    void deleteRental(Long id);
}
