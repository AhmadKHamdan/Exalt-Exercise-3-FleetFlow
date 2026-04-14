package com.fleet.ministry.api;

import java.time.LocalDate;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import com.fleet.ministry.generated.ValidateLicenseRequest;
import com.fleet.ministry.generated.ValidateLicenseResponse;
import com.fleet.ministry.service.LicenseService;

import lombok.RequiredArgsConstructor;

@Endpoint
@RequiredArgsConstructor
public class LicenseValidationEndpoint {

    private final LicenseService licenseService;

    @PayloadRoot(namespace = "http://fleet.com/ministry/license", localPart = "ValidateLicenseRequest")
    @ResponsePayload
    public ValidateLicenseResponse validateLicense(@RequestPayload ValidateLicenseRequest request) {
        return licenseService.getLicenseById(request.getLicenseNumber())
                .thenApplyAsync(license -> {
                    ValidateLicenseResponse response = new ValidateLicenseResponse();

                    if (!license.holderName().equalsIgnoreCase(request.getHolderName())) {
                        response.setValid(false);
                        response.setReason("Name does not match license record");
                        return response;
                    }

                    if (license.expiryDate().isBefore(LocalDate.now())) {
                        response.setValid(false);
                        response.setReason("License is expired");
                        return response;
                    }

                    response.setValid(true);
                    response.setReason("OK");
                    return response;
                })
                .exceptionally(ex -> {
                    ValidateLicenseResponse response = new ValidateLicenseResponse();
                    response.setValid(false);
                    response.setReason("License not found");
                    return response;
                })
                .join();
    }
}