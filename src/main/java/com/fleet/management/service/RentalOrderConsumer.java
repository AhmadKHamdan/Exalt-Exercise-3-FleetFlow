package com.fleet.management.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import com.fleet.gateway.events.RentalOrderEvent;
import com.fleet.gateway.kafka.Topics;

@Service
public class RentalOrderConsumer {

    @KafkaListener(topics = Topics.RENTAL_ORDERS, groupId = "management-group")
    public void listen(RentalOrderEvent event, @Header(KafkaHeaders.RECEIVED_PARTITION) int partition) {
        System.out.println("Partition: " + partition);
        System.out.println("Event: " + event.orderId() + " | " + event.type());
    }
}