package com.fleet.gateway.kafka;

import java.time.Instant;
import java.util.UUID;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.fleet.gateway.events.EventType;
import com.fleet.gateway.events.RentalOrderEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RentalOrderEventPublisher {

    private final KafkaTemplate<String, RentalOrderEvent> kafkaTemplate;

    public void publishCreated(String orderId) {
        send(new RentalOrderEvent(UUID.randomUUID().toString(), orderId, EventType.RENTAL_ORDER_CREATED,
                Instant.now()));
    }

    public void publishDeleted(String orderId) {
        send(new RentalOrderEvent(UUID.randomUUID().toString(), orderId, EventType.RENTAL_ORDER_DELETED,
                Instant.now()));
    }

    private void send(RentalOrderEvent event) {
        kafkaTemplate.send(Topics.RENTAL_ORDERS, event.orderId(), event);
    }
}