package org.example.precrime.stereotype

/**
 * Identifies a domain event: a full-fledged part of the domain model, a representation of something that happened
 * in the domain.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Stereotype
annotation class DomainEvent(
    /**
     * An identifier for the namespace of the event to group multiple events and let clients express their interest
     * in all events of a specific namespace. If not set, tooling may default this to the fully-qualified package
     * name of the annotated type.
     */
    val namespace: String = "",
    /**
     * An identifier for the name of the event used to abstract away from the type system and to guard against
     * refactorings. If not set, tooling may default this to the simple class name of the annotated type.
     */
    val name: String = "",
)
