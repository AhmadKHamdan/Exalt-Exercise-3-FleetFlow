package com.fleet.management.config;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import com.fleet.gateway.events.RentalOrderEvent;

@Configuration
public class KafkaConsumerConfig {

    @Bean
    ConsumerFactory<String, RentalOrderEvent> consumerFactory() {
        JsonDeserializer<RentalOrderEvent> deserializer = new JsonDeserializer<>(RentalOrderEvent.class);
        deserializer.addTrustedPackages("com.fleet.gateway.events");

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "management-group");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    ConcurrentKafkaListenerContainerFactory<String, RentalOrderEvent> kafkaListenerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, RentalOrderEvent> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        return factory;
    }
}