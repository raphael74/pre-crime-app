package org.example.precrime.stereotype

/**
 * Identifies a domain service: a significant process or transformation in the domain that is not a natural
 * responsibility of an entity or value object. The service contract is stated in the ubiquitous language of a
 * specific bounded context.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
@Stereotype(priority = 0)
annotation class DomainService
