package com.fleet.ministry.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.fleet.ministry.dtos.LicenseRequest;
import com.fleet.ministry.dtos.LicenseResponse;

public interface LicenseService {

    CompletableFuture<LicenseResponse> createLicense(LicenseRequest request);

    CompletableFuture<List<LicenseResponse>> getAllLicenses();

    CompletableFuture<LicenseResponse> getLicenseById(String licenseNumber);
}
