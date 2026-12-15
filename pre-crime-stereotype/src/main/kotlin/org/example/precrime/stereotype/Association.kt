package org.example.precrime.stereotype

import kotlin.reflect.KClass

/** An association to an [AggregateRoot]. */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FIELD, AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Stereotype(priority = 0)
annotation class Association(
    /** Defines the aggregate type. */
    val aggregateType: KClass<*> = Void::class,
)
