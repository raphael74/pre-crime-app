package org.example.precrime.stereotype

/**
 * Declares a field (or a getter) of a class to constitute the identity of the corresponding class. Primarily used
 * in [AggregateRoot] and [Entity] types.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FIELD, AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Stereotype(priority = 0)
annotation class Identity
