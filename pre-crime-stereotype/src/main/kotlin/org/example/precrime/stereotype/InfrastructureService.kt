package org.example.precrime.stereotype

/**
 * Identifies an infrastructure service: a technical service in the infrastructure ring that encapsulates the
 * interaction with an external system or technology (persistence, messaging, templating, ...) on behalf of the
 * inner rings. Infrastructure services typically implement a port defined in the domain or application ring and
 * contain no business logic of their own.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Stereotype(priority = 0)
annotation class InfrastructureService
