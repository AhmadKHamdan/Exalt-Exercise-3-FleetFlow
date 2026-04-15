package com.fleet.ministry.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.fleet.ministry.dtos.LicenseRequest;
import com.fleet.ministry.dtos.LicenseResponse;

/**
 * Defines license business operations
 */
public interface LicenseService {

    /**
     * @param request the license data to store
     * @return the saved license as a response DTO
     */
    CompletableFuture<LicenseResponse> createLicense(LicenseRequest request);

    /**
     * @return all licenses in the database
     */
    CompletableFuture<List<LicenseResponse>> getAllLicenses();

    /**
     * @param licenseNumber the license number to look up
     * @return the matching license
     */
    CompletableFuture<LicenseResponse> getLicenseById(String licenseNumber);
}
