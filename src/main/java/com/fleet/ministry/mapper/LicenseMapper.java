package com.fleet.ministry.mapper;

import org.springframework.stereotype.Component;

import com.fleet.ministry.dtos.LicenseResponse;
import com.fleet.ministry.model.License;

@Component
public class LicenseMapper {
    public LicenseResponse toResponse(License license) {
        return new LicenseResponse(license.getLicenseNumber(), license.getHolderName(), license.getDateOfBirth(),
                license.getNationalId(), license.getExpiryDate());
    }
}
