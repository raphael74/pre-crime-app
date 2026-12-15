package org.example.precrime.stereotype

/**
 * Identifies an application service: it orchestrates a use case by coordinating aggregates, repositories and
 * domain services. Application services contain no business logic of their own and are the entry point from the
 * infrastructure layer into the domain; transaction management is typically declared on the implementing class.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Stereotype(priority = 0)
annotation class ApplicationService
