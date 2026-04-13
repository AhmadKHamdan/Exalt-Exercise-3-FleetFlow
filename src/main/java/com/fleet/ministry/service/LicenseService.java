package com.fleet.ministry.service;

import com.fleet.gateway.dtos.LicenseResponse;

public interface LicenseService {

    LicenseResponse getLicenseByNumber(String number);
}
