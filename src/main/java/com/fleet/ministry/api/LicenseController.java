package com.fleet.ministry.api;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fleet.ministry.dtos.LicenseRequest;
import com.fleet.ministry.dtos.LicenseResponse;
import com.fleet.ministry.service.LicenseService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller for managing driver licenses
 * Exposes endpoints under /licenses
 */
@RestController
@RequestMapping("/licenses")
@RequiredArgsConstructor
public class LicenseController {

    private final LicenseService licenseService;

    /**
     * Creates and stores a new driver license
     *
     * @param request the license data to save
     * @return 200 with the created LicenseResponse
     */
    @PostMapping
    public CompletableFuture<ResponseEntity<LicenseResponse>> createLicense(
            @Valid @RequestBody LicenseRequest request) {
        return licenseService.createLicense(request).thenApplyAsync(ResponseEntity::ok);
    }

    /**
     * Returns all licenses
     *
     * @return 200 with a list of LicenseResponses
     */
    @GetMapping
    public CompletableFuture<ResponseEntity<List<LicenseResponse>>> getAllLicenses() {
        return licenseService.getAllLicenses().thenApplyAsync(ResponseEntity::ok);
    }
}
