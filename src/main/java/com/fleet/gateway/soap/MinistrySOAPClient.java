package com.fleet.gateway.soap;

import org.springframework.stereotype.Component;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import com.fleet.ministry.generated.ValidateLicenseRequest;
import com.fleet.ministry.generated.ValidateLicenseResponse;

/**
 * SOAP client used to communicate with the Ministry license validation service
 */
@Component
public class MinistrySOAPClient extends WebServiceGatewaySupport {

    /**
     * Sends a license validation request to the Ministry SOAP service
     *
     * @param request contains the licenseNumber and holderName to validate
     * @return the validation result with a valid flag and reason
     */
    public ValidateLicenseResponse validateLicense(ValidateLicenseRequest request) {
        return (ValidateLicenseResponse) getWebServiceTemplate().marshalSendAndReceive(request);
    }
}