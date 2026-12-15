package org.example.precrime.stereotype

/**
 * Identifies the infrastructure ring in an onion architecture. The infrastructure ring contains technical
 * implementations (persistence, messaging, web, etc.) and may depend on the application and domain rings.
 *
 * Kotlin has no package annotation target, so in this codebase the annotation is carried by a small marker type
 * declared in the infrastructure package (and its sub-packages are covered by the closest annotated parent package).
 * It can also be applied to individual types.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
annotation class InfrastructureRing
