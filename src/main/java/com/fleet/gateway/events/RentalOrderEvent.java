package com.fleet.gateway.events;

import java.time.Instant;

public record RentalOrderEvent(String eventId, String orderId, EventType type, Instant timestamp) {

}