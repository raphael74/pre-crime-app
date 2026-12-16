package org.example.precrime.stereotype

/**
 * Identifies an infrastructure service: a technical service port defined in the domain ring that encapsulates the
 * interaction with an external system or technology (persistence, messaging, templating, ...) on behalf of the
 * domain. The implementation lives in the infrastructure ring and does not carry this annotation; the annotation
 * marks the domain-side contract only.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Stereotype(priority = 0)
annotation class InfrastructureService
