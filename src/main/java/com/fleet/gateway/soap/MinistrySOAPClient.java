package com.fleet.gateway.soap;

import org.springframework.stereotype.Component;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import com.fleet.ministry.generated.ValidateLicenseRequest;
import com.fleet.ministry.generated.ValidateLicenseResponse;

@Component
public class MinistrySOAPClient extends WebServiceGatewaySupport {
    
    public ValidateLicenseResponse validateLicense(ValidateLicenseRequest request) {
        return (ValidateLicenseResponse) getWebServiceTemplate().marshalSendAndReceive(request);
    }
}