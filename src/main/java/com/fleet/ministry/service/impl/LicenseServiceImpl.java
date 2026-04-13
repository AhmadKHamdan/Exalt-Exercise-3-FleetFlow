package com.fleet.ministry.service.impl;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.aerospike.client.AerospikeException;
import com.aerospike.client.ResultCode;
import com.fleet.ministry.dtos.LicenseRequest;
import com.fleet.ministry.dtos.LicenseResponse;
import com.fleet.ministry.mapper.LicenseMapper;
import com.fleet.ministry.model.License;
import com.fleet.ministry.repository.LicenseRepository;
import com.fleet.ministry.service.LicenseService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LicenseServiceImpl implements LicenseService {

    private final LicenseRepository licenseRepository;
    private final LicenseMapper mapper;

    @Override
    public CompletableFuture<LicenseResponse> createLicense(LicenseRequest request) {
        License license = new License(request.licenseNumber(), request.holderName(), request.dateOfBirth(),
                request.nationalId(), request.expiryDate());
        return licenseRepository.save(license).thenApply(v -> mapper.toResponse(license))
                .exceptionally(ex -> {
                    if (ex.getCause() instanceof AerospikeException ae
                            && ae.getResultCode() == ResultCode.KEY_EXISTS_ERROR) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                "License with number " + request.licenseNumber() + " already exists");
                    }
                    throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");
                });
    }

    @Override
    public CompletableFuture<List<LicenseResponse>> getAllLicenses() {
        return licenseRepository.findAll().thenApply(licenses -> licenses.stream().map(mapper::toResponse).toList());
    }

    @Override
    public CompletableFuture<LicenseResponse> getLicenseById(String licenseNumber) {
        return licenseRepository.findById(licenseNumber)
                .thenApply(license -> {
                    if (license == null)
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "License not found: " + licenseNumber);
                    return mapper.toResponse(license);
                });
    }
}
