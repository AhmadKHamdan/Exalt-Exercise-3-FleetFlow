package com.fleet.ministry.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.aerospike.mapping.Document;
import org.springframework.data.annotation.Id;

import java.time.LocalDate;

@Document(collection = "licenses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class License {

    @Id
    private String licenseNumber;
    private String holderName;
    private LocalDate dateOfBirth;
    private String nationalId;
    private LocalDate expiryDate;
    private boolean valid;
}
