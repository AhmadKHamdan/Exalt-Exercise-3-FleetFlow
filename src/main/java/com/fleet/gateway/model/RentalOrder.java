package com.fleet.gateway.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.aerospike.mapping.Document;
import org.springframework.data.annotation.Id;

import java.time.LocalDate;

@Document(collection = "rental-orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RentalOrder {

    @Id
    private String orderId;
    private String customerName;
    private LocalDate customerDateOfBirth;
    private String licenseNumber;
    private String carId;
    private String region;
    private String status;
}