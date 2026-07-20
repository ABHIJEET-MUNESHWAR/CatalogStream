package com.abhijeet.catalogstream.domain.event;

import java.time.Instant;

/**
 * Sealed root of all catalog domain events emitted to the event bus.
 */
public sealed interface DomainEvent permits ProductUpsertedEvent {

    Instant occurredAt();

    String type();
}
