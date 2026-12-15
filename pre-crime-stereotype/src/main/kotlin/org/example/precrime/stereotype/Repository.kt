package org.example.precrime.stereotype

/**
 * Identifies a repository. Repositories simulate a collection of aggregates to which aggregate instances can be
 * added and removed, and usually expose an API to select a subset of aggregates matching certain criteria.
 * Persistence-mechanism-specific APIs must not leak into client code.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Stereotype(priority = 0)
annotation class Repository
