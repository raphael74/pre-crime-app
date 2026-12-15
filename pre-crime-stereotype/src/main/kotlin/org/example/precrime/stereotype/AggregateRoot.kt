package org.example.precrime.stereotype

/**
 * Identifies an aggregate root, i.e. the root entity of an aggregate. An aggregate is a cluster of consistent rules
 * formed around a set of entities by defining invariants over its properties. Aggregates usually refer to other
 * aggregates by their identifier and act as scope of consistency.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Entity
@Stereotype(priority = 0)
annotation class AggregateRoot
