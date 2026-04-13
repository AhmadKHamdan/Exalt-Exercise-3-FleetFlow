package com.fleet.ministry.repository;

import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.aerospike.client.AerospikeClient;
import com.aerospike.client.AerospikeException;
import com.aerospike.client.Bin;
import com.aerospike.client.Key;
import com.aerospike.client.async.NioEventLoops;
import com.aerospike.client.listener.WriteListener;
import com.aerospike.client.policy.RecordExistsAction;
import com.aerospike.client.policy.WritePolicy;
import com.fleet.ministry.model.License;

@Repository
public class LicenseRepository {

    private static final String SET_NAME = "licenses";
    private final AerospikeClient client;
    private final NioEventLoops eventLoops;
    private final String namespace;

    public LicenseRepository(AerospikeClient client, NioEventLoops eventLoops,
            @Value("${aerospike.namespace}") String namespace) {
        this.client = client;
        this.eventLoops = eventLoops;
        this.namespace = namespace;
    }

    public CompletableFuture<Void> save(License license) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        WritePolicy writePolicy = new WritePolicy(client.writePolicyDefault);
        writePolicy.recordExistsAction = RecordExistsAction.CREATE_ONLY;

        Key key = new Key(namespace, SET_NAME, license.getLicenseNumber());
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
                future.completeExceptionally(e);
            }
        }, writePolicy, key, bins);

        return future;
    }
}
