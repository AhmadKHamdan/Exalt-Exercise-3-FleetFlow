package com.fleet.gateway.repository;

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
import com.aerospike.client.async.NioEventLoops;
import com.aerospike.client.listener.RecordSequenceListener;
import com.aerospike.client.listener.WriteListener;
import com.aerospike.client.policy.RecordExistsAction;
import com.aerospike.client.policy.ScanPolicy;
import com.aerospike.client.policy.WritePolicy;
import com.fleet.gateway.model.RentalOrder;

@Repository
public class RentalOrderRepository {

    private static final String SET_NAME = "rental_orders";
    private final AerospikeClient client;
    private final NioEventLoops eventLoops;
    private final String namespace;

    public RentalOrderRepository(AerospikeClient client, NioEventLoops eventLoops,
            @Value("${aerospike.namespace}") String namespace) {
        this.client = client;
        this.eventLoops = eventLoops;
        this.namespace = namespace;
    }

    public CompletableFuture<RentalOrder> save(RentalOrder order) {
        CompletableFuture<RentalOrder> future = new CompletableFuture<>();

        WritePolicy writePolicy = new WritePolicy(client.writePolicyDefault);
        writePolicy.recordExistsAction = RecordExistsAction.CREATE_ONLY;

        Key key = new Key(namespace, SET_NAME, order.getOrderId());
        Bin[] bins = {
                new Bin("customerName", order.getCustomerName()),
                new Bin("customerDOB", order.getCustomerDateOfBirth().toString()),
                new Bin("licenseNumber", order.getLicenseNumber()),
                new Bin("carNumberPlate", order.getCarNumberPlate()),
                new Bin("carBrand", order.getCarBrand()),
                new Bin("carModel", order.getCarModel()),
                new Bin("region", order.getRegion()),
        };

        client.put(eventLoops.next(), new WriteListener() {
            @Override
            public void onSuccess(Key key) {
                future.complete(order);
            }

            @Override
            public void onFailure(AerospikeException e) {
                future.completeExceptionally(e);
            }
        }, writePolicy, key, bins);

        return future;
    }

    public CompletableFuture<List<RentalOrder>> findAll() {
        CompletableFuture<List<RentalOrder>> future = new CompletableFuture<>();
        List<RentalOrder> rentalOrders = new ArrayList<>();

        ScanPolicy scanPolicy = new ScanPolicy();

        client.scanAll(eventLoops.next(), new RecordSequenceListener() {
            @Override
            public void onRecord(Key key, Record record) throws AerospikeException {
                rentalOrders.add(new RentalOrder(key.userKey.toString(), record.getString("customerName"),
                        LocalDate.parse(record.getString("customerDOB")), record.getString("licenseNumber"),
                        record.getString("carNumberPlate"), record.getString("carBrand"), record.getString("carModel"),
                        record.getString("region")));
            }

            @Override
            public void onSuccess() {
                future.complete(rentalOrders);
            }

            @Override
            public void onFailure(AerospikeException e) {
                future.completeExceptionally(e);
            }
        }, scanPolicy, namespace, SET_NAME);

        return future;
    }
}
