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
import com.aerospike.client.async.NioEventLoops;
import com.aerospike.client.listener.DeleteListener;
import com.aerospike.client.listener.RecordListener;
import com.aerospike.client.listener.RecordSequenceListener;
import com.aerospike.client.listener.WriteListener;
import com.aerospike.client.policy.RecordExistsAction;
import com.aerospike.client.policy.ScanPolicy;
import com.aerospike.client.policy.WritePolicy;
import com.fleet.common.exception.NotFoundException;
import com.fleet.gateway.model.RentalOrder;

/**
 * Repository responsible for storing and retrieving order entities from the
 * database
 */
@Repository
public class RentalOrderRepository {

    private static final String SET_NAME = "rental_orders";
    private final AerospikeClient client;
    private final NioEventLoops eventLoops;
    private final String namespace;
    private final WritePolicy writePolicy;
    private final ScanPolicy scanPolicy = new ScanPolicy();

    public RentalOrderRepository(AerospikeClient client, NioEventLoops eventLoops,
            @Value("${aerospike.namespace}") String namespace) {
        this.client = client;
        this.eventLoops = eventLoops;
        this.namespace = namespace;

        this.writePolicy = new WritePolicy(client.writePolicyDefault);
        this.writePolicy.recordExistsAction = RecordExistsAction.CREATE_ONLY;
    }

    /**
     * Saves a new rental order
     *
     * @param order the order to store
     * @return a future resolving to the saved order
     */
    public CompletableFuture<RentalOrder> save(RentalOrder order) {
        CompletableFuture<RentalOrder> future = new CompletableFuture<>();
        Key key = new Key(namespace, SET_NAME, order.getOrderId());

        Bin[] bins = {
                new Bin("customerName", order.getCustomerName()),
                new Bin("licenseNumber", order.getLicenseNumber()),
                new Bin("carNumberPlate", order.getCarNumberPlate()),
                new Bin("carBrand", order.getCarBrand()),
                new Bin("carModel", order.getCarModel()),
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

    /**
     * Scans and returns all rental order records
     *
     * @return a future resolving to a list of all orders
     */
    public CompletableFuture<List<RentalOrder>> findAll() {
        CompletableFuture<List<RentalOrder>> future = new CompletableFuture<>();
        List<RentalOrder> list = new ArrayList<>();

        client.scanAll(eventLoops.next(), new RecordSequenceListener() {
            @Override
            public void onRecord(Key key, Record record) {
                list.add(mapRecord(key, record));
            }

            @Override
            public void onSuccess() {
                future.complete(list);
            }

            @Override
            public void onFailure(AerospikeException e) {
                future.completeExceptionally(e);
            }
        }, scanPolicy, namespace, SET_NAME);

        return future;
    }

    /**
     * Looks up a rental order by its ID
     *
     * @param orderId the order ID to search for
     * @return a future resolving to the found order
     */
    public CompletableFuture<RentalOrder> findById(String orderId) {
        CompletableFuture<RentalOrder> future = new CompletableFuture<>();
        Key key = new Key(namespace, SET_NAME, orderId);

        client.get(eventLoops.next(), new RecordListener() {
            @Override
            public void onSuccess(Key key, Record record) {
                if (record == null) {
                    future.completeExceptionally(NotFoundException.forOrder(orderId));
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
     * Deletes a rental order by its ID
     *
     * @param orderId the ID of the order to delete
     * @return a future that completes when the deletion succeeds
     */
    public CompletableFuture<Void> deleteById(String orderId) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        Key key = new Key(namespace, SET_NAME, orderId);

        client.delete(eventLoops.next(), new DeleteListener() {
            @Override
            public void onSuccess(Key key, boolean existed) {
                if (!existed) {
                    future.completeExceptionally(NotFoundException.forOrder(orderId));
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

    private RentalOrder mapRecord(Key key, Record record) {
        return new RentalOrder(key.userKey.toString(), record.getString("customerName"),
                record.getString("licenseNumber"), record.getString("carNumberPlate"), record.getString("carBrand"),
                record.getString("carModel"));
    }
}
