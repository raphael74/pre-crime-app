package org.example.precrime.stereotype

/**
 * Identifies the domain ring in an onion architecture. The domain ring is the inner-most ring in the onion and is
 * only coupled to itself. It combines behaviour (logic), state (data) and the interfaces needed for e.g. storing
 * and retrieving data, i.e. repository interfaces.
 *
 * Kotlin has no package annotation target, so in this codebase the annotation is carried by a small marker type
 * declared in the domain package (and its sub-packages are covered by the closest annotated parent package). It can
 * also be applied to individual types.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
annotation class DomainRing
