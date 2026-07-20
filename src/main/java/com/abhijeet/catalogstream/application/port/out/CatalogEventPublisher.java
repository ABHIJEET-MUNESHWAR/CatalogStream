package com.abhijeet.catalogstream.application.port.out;

import com.abhijeet.catalogstream.domain.event.DomainEvent;

/**
 * Outbound port: publishes catalog domain events to downstream consumers.
 */
public interface CatalogEventPublisher {

    void publish(DomainEvent event);
}
