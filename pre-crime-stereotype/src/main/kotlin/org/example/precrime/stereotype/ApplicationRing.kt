package org.example.precrime.stereotype

/**
 * Identifies the application ring in an onion architecture. The application ring orchestrates domain types and
 * interfaces to infrastructure concerns, but contains no business logic and no infrastructure implementation.
 *
 * Kotlin has no package annotation target, so in this codebase the annotation is carried by a small marker type
 * declared in the application package (and its sub-packages are covered by the closest annotated parent package). It
 * can also be applied to individual types.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
annotation class ApplicationRing
