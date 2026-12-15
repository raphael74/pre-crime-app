package org.example.precrime.stereotype

/** Identifies a domain event publisher, i.e. logic to publish a [DomainEvent]. */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Stereotype
annotation class DomainEventPublisher(
    /**
     * Optional identification of the domain event published by this publisher. Refers to the combination of
     * [DomainEvent.namespace] and [DomainEvent.name], separated by '.' (dot).
     */
    val publishes: String = "",
    /** Marks the type of the publisher: internal consumption or externalized events. */
    val type: PublisherType = PublisherType.UNDEFINED,
) {
    /** The type of a domain event publisher. */
    enum class PublisherType {
        /** The events published are intended for internal usage. */
        INTERNAL,

        /** The events published are intended for external usage. */
        EXTERNAL,

        /** The target audience of the events is undefined (default). */
        UNDEFINED,
    }
}
