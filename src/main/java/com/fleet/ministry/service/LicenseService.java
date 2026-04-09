package com.fleet.ministry.service;

import com.fleet.common.dtos.LicenseResponse;

public interface LicenseService {

    LicenseResponse getLicenseByNumber(String number);
}
