package com.fleet.gateway.repository;

import com.aerospike.client.AerospikeClient;
import com.aerospike.client.AerospikeException;
import com.aerospike.client.Bin;
import com.aerospike.client.Key;
import com.aerospike.client.async.NioEventLoops;
import com.aerospike.client.listener.WriteListener;
import com.fleet.gateway.model.Car;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.concurrent.CompletableFuture;

@Repository
public class CarRepository {

    private final AerospikeClient client;
    private final NioEventLoops eventLoops;

    @Value("${spring.data.aerospike.namespace}")
    private String namespace;

    public CarRepository(AerospikeClient client, NioEventLoops eventLoops) {
        this.client = client;
        this.eventLoops = eventLoops;
    }

    public CompletableFuture<Void> save(Car car) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        String set = "cars";
        Key key = new Key(namespace, set, car.getId());
        Bin[] bins = {
                new Bin("brand", car.getBrand()),
                new Bin("model", car.getModel()),
                new Bin("region", car.getRegion()),
                new Bin("available", car.isAvailable())
        };

        client.put(eventLoops.next(), new WriteListener() {
            @Override
            public void onSuccess(Key key) {
                future.complete(null);
            }

            @Override
            public void onFailure(AerospikeException exception) {
                future.completeExceptionally(exception);
            }
        }, null, key, bins);

        return future;
    }
}
