package org.example.precrime.domain

interface DomainEventPublisher {
    /**
     * Publishes a domain event or a collection of domain events.
     * Different event types are automatically routed to separate topics.
     */
    @org.example.precrime.stereotype.DomainEventPublisher
    fun publish(event: Any)
}
