package com.fleet.management.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import com.fleet.gateway.events.RentalOrderEvent;
import com.fleet.gateway.kafka.Topics;

/**
 * Consumes rental order events from kafka
 */
@Service
public class RentalOrderConsumer {

    /**
     * Handles incoming rental order events from kafka
     *
     * @param event     the event received from the kafka topic
     * @param partition the kafka partition from which the event was consumed
     */
    @KafkaListener(topics = Topics.RENTAL_ORDERS, groupId = "management-group")
    public void listen(RentalOrderEvent event, @Header(KafkaHeaders.RECEIVED_PARTITION) int partition) {
        System.out.println("Partition: " + partition);
        System.out.println("Event: " + event.orderId() + " | " + event.type());
    }
}