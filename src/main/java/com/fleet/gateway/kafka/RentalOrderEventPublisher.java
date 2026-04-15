package com.fleet.gateway.kafka;

import java.time.Instant;
import java.util.UUID;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.fleet.gateway.events.EventType;
import com.fleet.gateway.events.RentalOrderEvent;

import lombok.RequiredArgsConstructor;

/**
 * Publishes rental order events to kafka
 */
@Service
@RequiredArgsConstructor
public class RentalOrderEventPublisher {

    private final KafkaTemplate<String, RentalOrderEvent> kafkaTemplate;

    /**
     * Publishes an event indicating that a rental order has been created.
     *
     * @param orderId the identifier of the newly created rental order
     */
    public void publishCreated(String orderId) {
        send(new RentalOrderEvent(UUID.randomUUID().toString(), orderId, EventType.RENTAL_ORDER_CREATED,
                Instant.now()));
    }

    /**
     * Publishes an event indicating that a rental order has been deleted.
     *
     * @param orderId the identifier of the newly created rental order
     */
    public void publishDeleted(String orderId) {
        send(new RentalOrderEvent(UUID.randomUUID().toString(), orderId, EventType.RENTAL_ORDER_DELETED,
                Instant.now()));
    }

    /**
     * Sends a rental order event to Kafka.
     *
     * @param event the rental order event to publish
     */
    private void send(RentalOrderEvent event) {
        kafkaTemplate.send(Topics.RENTAL_ORDERS, event.orderId(), event);
    }
}