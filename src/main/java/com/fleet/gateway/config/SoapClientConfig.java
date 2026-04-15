package com.fleet.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;

import com.fleet.gateway.soap.MinistrySOAPClient;
import com.fleet.ministry.generated.ValidateLicenseRequest;
import com.fleet.ministry.generated.ValidateLicenseResponse;

@Configuration
public class SoapClientConfig {

    @Bean
    Jaxb2Marshaller marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setClassesToBeBound(ValidateLicenseRequest.class, ValidateLicenseResponse.class);
        return marshaller;
    }

    @Bean
    MinistrySOAPClient ministrySOAPClient(Jaxb2Marshaller marshaller) {
        MinistrySOAPClient client = new MinistrySOAPClient();
        client.setDefaultUri("http://localhost:8080/ws");
        client.setMarshaller(marshaller);
        client.setUnmarshaller(marshaller);
        return client;
    }
}