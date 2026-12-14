package org.example.precrime.stereotype

/** Identifies a domain event handler, i.e. logic to process a [DomainEvent]. */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Stereotype
annotation class DomainEventHandler(
    /**
     * Optional identification of the namespace of the domain event handled by this handler. Refers to
     * [DomainEvent.namespace]. When left at the default, the method signature makes clear what event is consumed.
     */
    val namespace: String = "",
    /**
     * Optional identification of the name of the domain event handled by this handler. Refers to
     * [DomainEvent.name]. When left at the default, the method signature makes clear what event is consumed.
     */
    val name: String = "",
)
