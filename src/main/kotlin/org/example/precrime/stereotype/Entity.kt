package org.example.precrime.stereotype

/**
 * Identifies an entity: a thread of continuity and identity going through a lifecycle, though its attributes may
 * change. The model must define what it means to be the same entity.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Stereotype(priority = 10)
annotation class Entity
