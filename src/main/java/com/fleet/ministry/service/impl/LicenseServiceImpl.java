package com.fleet.ministry.service.impl;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.stereotype.Service;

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
        return licenseRepository.save(license).thenApplyAsync(v -> mapper.toResponse(license));
    }

    @Override
    public CompletableFuture<List<LicenseResponse>> getAllLicenses() {
        return licenseRepository.findAll().thenApplyAsync(licenses -> licenses.stream().map(mapper::toResponse).toList());
    }

    @Override
    public CompletableFuture<LicenseResponse> getLicenseById(String licenseNumber) {
        return licenseRepository.findById(licenseNumber).thenApplyAsync(mapper::toResponse);
    }
}
