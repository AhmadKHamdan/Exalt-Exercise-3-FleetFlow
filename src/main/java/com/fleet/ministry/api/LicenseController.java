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

@RestController
@RequestMapping("/licenses")
@RequiredArgsConstructor
public class LicenseController {

    private final LicenseService licenseService;

    @PostMapping
    public CompletableFuture<ResponseEntity<LicenseResponse>> createLicense(
            @Valid @RequestBody LicenseRequest request) {
        return licenseService.createLicense(request).thenApplyAsync(ResponseEntity::ok);
    }

    @GetMapping
    public CompletableFuture<ResponseEntity<List<LicenseResponse>>> getAllLicenses() {
        return licenseService.getAllLicenses().thenApplyAsync(ResponseEntity::ok);
    }
}
