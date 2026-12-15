package org.example.precrime.stereotype

/**
 * Identifies a factory. Factories encapsulate the responsibility of creating complex objects in general and
 * aggregates in particular. Objects returned by factory methods are guaranteed to be in a valid state.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Stereotype(priority = 0)
annotation class Factory
