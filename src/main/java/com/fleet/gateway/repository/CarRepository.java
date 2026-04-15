package com.fleet.gateway.repository;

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
import com.aerospike.client.listener.DeleteListener;
import com.aerospike.client.listener.RecordListener;
import com.aerospike.client.listener.RecordSequenceListener;
import com.aerospike.client.listener.WriteListener;
import com.aerospike.client.policy.RecordExistsAction;
import com.aerospike.client.policy.ScanPolicy;
import com.aerospike.client.policy.WritePolicy;
import com.fleet.common.exception.DuplicateEntityException;
import com.fleet.common.exception.NotFoundException;
import com.fleet.gateway.model.Car;

/**
 * Repository responsible for storing and retrieving car entities from the
 * database
 */
@Repository
public class CarRepository {

    private static final String SET = "cars";
    private final AerospikeClient client;
    private final NioEventLoops eventLoops;
    private final String namespace;
    private final WritePolicy writePolicy;
    private final WritePolicy updatePolicy;
    private final ScanPolicy scanPolicy = new ScanPolicy();

    public CarRepository(AerospikeClient client, NioEventLoops eventLoops,
            @Value("${aerospike.namespace}") String namespace) {
        this.client = client;
        this.eventLoops = eventLoops;
        this.namespace = namespace;

        this.writePolicy = new WritePolicy(client.writePolicyDefault);
        this.writePolicy.recordExistsAction = RecordExistsAction.CREATE_ONLY;

        this.updatePolicy = new WritePolicy(client.writePolicyDefault);
        this.updatePolicy.recordExistsAction = RecordExistsAction.UPDATE_ONLY;
    }

    /**
     * Saves a new car
     *
     * @param car the car to store
     * @return a future resolving to the saved car
     */
    public CompletableFuture<Void> save(Car car) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        Key key = new Key(namespace, SET, car.getNumberPlate());

        Bin[] bins = {
                new Bin("brand", car.getBrand()),
                new Bin("model", car.getModel()),
                new Bin("available", car.isAvailable())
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
                            "Car with number plate " + car.getNumberPlate() + " already exists"));
                    return;
                }
                future.completeExceptionally(e);
            }
        }, writePolicy, key, bins);

        return future;
    }

    /**
     * Scans and returns all car records
     *
     * @return a future resolving to a list of all cars
     */
    public CompletableFuture<List<Car>> findAll() {
        CompletableFuture<List<Car>> future = new CompletableFuture<>();
        List<Car> cars = new ArrayList<>();

        client.scanAll(eventLoops.next(), new RecordSequenceListener() {
            @Override
            public void onRecord(Key key, Record record) {
                cars.add(mapRecord(key, record));
            }

            @Override
            public void onSuccess() {
                future.complete(cars);
            }

            @Override
            public void onFailure(AerospikeException e) {
                future.completeExceptionally(e);
            }
        }, scanPolicy, namespace, SET);

        return future;
    }

    /**
     * Looks up a car by its number plate
     *
     * @param numberPlate the car number plate to search for
     * @return a future resolving to the found car
     */
    public CompletableFuture<Car> findById(String numberPlate) {
        CompletableFuture<Car> future = new CompletableFuture<>();
        Key key = new Key(namespace, SET, numberPlate);

        client.get(eventLoops.next(), new RecordListener() {
            @Override
            public void onSuccess(Key key, Record record) {
                if (record == null) {
                    future.completeExceptionally(NotFoundException.forCar(numberPlate));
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

    /**
     * Deletes a car by its number plate
     *
     * @param numberPlate the number plate of the car to delete
     * @return a future that completes when the deletion succeeds
     */
    public CompletableFuture<Void> deleteById(String numberPlate) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        Key key = new Key(namespace, SET, numberPlate);

        client.delete(eventLoops.next(), new DeleteListener() {
            @Override
            public void onSuccess(Key key, boolean existed) {
                if (!existed) {
                    future.completeExceptionally(NotFoundException.forCar(numberPlate));
                    return;
                }

                future.complete(null);
            }

            @Override
            public void onFailure(AerospikeException e) {
                future.completeExceptionally(e);
            }
        }, client.writePolicyDefault, key);

        return future;
    }

    /**
     * 
     * @param numberPlate
     * @param available
     * @return
     */
    public CompletableFuture<Void> setAvailable(String numberPlate, boolean available) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        Key key = new Key(namespace, SET, numberPlate);
        Bin bin = new Bin("available", available);

        client.put(eventLoops.next(), new WriteListener() {
            @Override
            public void onSuccess(Key key) {
                future.complete(null);
            }

            @Override
            public void onFailure(AerospikeException e) {
                future.completeExceptionally(e);
            }
        }, updatePolicy, key, bin);

        return future;
    }

    private Car mapRecord(Key key, Record record) {
        return new Car(key.userKey.toString(), record.getString("brand"), record.getString("model"),
                record.getBoolean("available"));
    }
}
