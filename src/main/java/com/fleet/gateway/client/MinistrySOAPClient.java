package com.fleet.gateway.client;

import org.springframework.stereotype.Component;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import com.fleet.ministry.generated.ValidateLicenseRequest;
import com.fleet.ministry.generated.ValidateLicenseResponse;

@Component
public class MinistrySOAPClient extends WebServiceGatewaySupport {

    private final String ministryUrl = "http://localhost:8080/ws";

    public ValidateLicenseResponse validateLicense(ValidateLicenseRequest request) {
        return (ValidateLicenseResponse) getWebServiceTemplate().marshalSendAndReceive(ministryUrl, request);
    }
}