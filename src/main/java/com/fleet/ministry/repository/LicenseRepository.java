package com.fleet.ministry.repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.aerospike.client.AerospikeClient;
import com.aerospike.client.AerospikeException;
import com.aerospike.client.Bin;
import com.aerospike.client.Key;
import com.aerospike.client.Record;
import com.aerospike.client.ResultCode;
import com.aerospike.client.async.NioEventLoops;
import com.aerospike.client.listener.RecordListener;
import com.aerospike.client.listener.RecordSequenceListener;
import com.aerospike.client.listener.WriteListener;
import com.aerospike.client.policy.RecordExistsAction;
import com.aerospike.client.policy.ScanPolicy;
import com.aerospike.client.policy.WritePolicy;
import com.fleet.common.exception.DuplicateEntityException;
import com.fleet.common.exception.NotFoundException;
import com.fleet.ministry.model.License;

/**
 * Repository responsible for storing and retrieving license entities from the
 * database
 */
@Repository
public class LicenseRepository {

    private static final String SET = "licenses";
    private final AerospikeClient client;
    private final NioEventLoops eventLoops;
    private final String namespace;
    private final WritePolicy writePolicy;
    private final ScanPolicy scanPolicy = new ScanPolicy();

    public LicenseRepository(AerospikeClient client, NioEventLoops eventLoops,
            @Value("${aerospike.namespace}") String namespace) {
        this.client = client;
        this.eventLoops = eventLoops;
        this.namespace = namespace;

        this.writePolicy = new WritePolicy(client.writePolicyDefault);
        this.writePolicy.recordExistsAction = RecordExistsAction.CREATE_ONLY;
    }

    /**
     * Saves a new license
     *
     * @param license the license to store
     * @return a future resolving to the saved license
     */
    public CompletableFuture<Void> save(License license) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        Key key = new Key(namespace, SET, license.getLicenseNumber());

        Bin[] bins = {
                new Bin("holderName", license.getHolderName()),
                new Bin("dateOfBirth", license.getDateOfBirth().toString()),
                new Bin("nationalId", license.getNationalId()),
                new Bin("expiryDate", license.getExpiryDate().toString()),
        };

        client.put(eventLoops.next(), new WriteListener() {
            @Override
            public void onSuccess(Key key) {
                future.complete(null);
            }

            @Override
            public void onFailure(AerospikeException e) {
                if (e.getResultCode() == ResultCode.KEY_EXISTS_ERROR) {
                    future.completeExceptionally(new DuplicateEntityException(
                            "License with number " + license.getLicenseNumber() + " already exists"));
                    return;
                }

                future.completeExceptionally(e);
            }
        }, writePolicy, key, bins);

        return future;
    }

    /**
     * Scans and returns all license records
     *
     * @return a future resolving to a list of all licenses
     */
    public CompletableFuture<List<License>> findAll() {
        CompletableFuture<List<License>> future = new CompletableFuture<>();
        List<License> licenses = new ArrayList<>();

        client.scanAll(eventLoops.next(), new RecordSequenceListener() {
            @Override
            public void onRecord(Key key, Record record) throws AerospikeException {
                licenses.add(mapRecord(key, record));
            }

            @Override
            public void onSuccess() {
                future.complete(licenses);
            }

            @Override
            public void onFailure(AerospikeException e) {
                future.completeExceptionally(e);
            }
        }, scanPolicy, namespace, SET);

        return future;
    }

    /**
     * Looks up a license by its number
     *
     * @param licenseNumber the license number to search for
     * @return a future resolving to the found license
     */
    public CompletableFuture<License> findById(String licenseNumber) {
        CompletableFuture<License> future = new CompletableFuture<>();
        Key key = new Key(namespace, SET, licenseNumber);

        client.get(eventLoops.next(), new RecordListener() {
            @Override
            public void onSuccess(Key key, Record record) {
                if (record == null) {
                    future.completeExceptionally(NotFoundException.forLicense(licenseNumber));
                    return;
                }
                future.complete(mapRecord(key, record));
            }

            @Override
            public void onFailure(AerospikeException e) {
                future.completeExceptionally(e);
            }
        }, null, key);

        return future;
    }

    private License mapRecord(Key key, Record record) {
        return new License(key.userKey.toString(), record.getString("holderName"),
                LocalDate.parse(record.getString("dateOfBirth")), record.getString("nationalId"),
                LocalDate.parse(record.getString("expiryDate")));
    }
}
