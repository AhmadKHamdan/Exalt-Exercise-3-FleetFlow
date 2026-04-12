package com.fleet.gateway.repository;

import com.aerospike.client.*;
import com.aerospike.client.Record;
import com.aerospike.client.async.NioEventLoops;
import com.aerospike.client.listener.DeleteListener;
import com.aerospike.client.listener.RecordSequenceListener;
import com.aerospike.client.listener.WriteListener;
import com.aerospike.client.policy.RecordExistsAction;
import com.aerospike.client.policy.ScanPolicy;
import com.aerospike.client.policy.WritePolicy;
import com.fleet.gateway.model.Car;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Repository
public class CarRepository {

    private static final String setName = "cars";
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

        WritePolicy writePolicy = new WritePolicy(client.writePolicyDefault);
        writePolicy.recordExistsAction = RecordExistsAction.CREATE_ONLY;

        Key key = new Key(namespace, setName, car.getNumberPlate());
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
            public void onFailure(AerospikeException e) {
                future.completeExceptionally(e);
            }
        }, writePolicy, key, bins);

        return future;
    }

    public CompletableFuture<List<Car>> findAll() {
        CompletableFuture<List<Car>> future = new CompletableFuture<>();
        List<Car> cars = new ArrayList<>();

        ScanPolicy scanPolicy = new ScanPolicy();

        client.scanAll(eventLoops.next(), new RecordSequenceListener() {
            @Override
            public void onRecord(Key key, Record record) throws AerospikeException {
                cars.add(new Car(
                        key.userKey.toString(),
                        record.getString("brand"),
                        record.getString("model"),
                        record.getString("region"),
                        record.getBoolean("available")
                ));
            }

            @Override
            public void onSuccess() {
                future.complete(cars);
            }

            @Override
            public void onFailure(AerospikeException e) {
                future.completeExceptionally(e);
            }
        }, scanPolicy, namespace, setName);

        return future;
    }

    public CompletableFuture<Void> deleteById(String id) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        Key key = new Key(namespace, setName, id);

        client.delete(eventLoops.next(), new DeleteListener() {
            @Override
            public void onSuccess(Key key, boolean existed) {
                if (existed) {
                    future.complete(null);
                } else {
                    future.completeExceptionally(new RuntimeException("Car not found: " + id));
                }
            }

            @Override
            public void onFailure(AerospikeException e) {
                future.completeExceptionally(e);
            }
        }, client.writePolicyDefault, key);

        return future;
    }

}
