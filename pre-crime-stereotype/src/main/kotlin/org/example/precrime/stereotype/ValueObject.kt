package org.example.precrime.stereotype

/**
 * Identifies a value object. Domain concepts modelled as value objects have no conceptual identity or lifecycle.
 * Implementations should be immutable; operations on them are side-effect free.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Stereotype(priority = 30)
annotation class ValueObject
