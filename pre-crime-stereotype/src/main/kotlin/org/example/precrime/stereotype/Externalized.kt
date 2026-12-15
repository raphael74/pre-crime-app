package org.example.precrime.stereotype

/**
 * Marks domain events as to be externalized, which means that they are intended to be published to infrastructure
 * outside the application.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Stereotype
annotation class Externalized(
    /** The logical target name. Will default to a strategy defined by configuration if empty. */
    val value: String = "",
    /** The logical target name. Will default to a strategy defined by configuration if empty. */
    val target: String = "",
)
