package org.example.precrime.stereotype

/**
 * Meta-annotation declaring a type or annotation to represent a stereotypical design or architecture element.
 * Mirrors the stereotype concept previously provided by jMolecules. See `package-info.java` in this package for
 * an overview of the stereotypes defined here.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
@MustBeDocumented
annotation class Stereotype(
    /** Alias of [name]. */
    val value: String = "",
    /** Human-readable name of the stereotype. */
    val name: String = "",
    /** Identifier of the stereotype. */
    val id: String = "",
    /** Identifiers of the groups the stereotype belongs to. */
    val groups: Array<String> = [],
    /** Priority of the stereotype (lower value implies higher priority). */
    val priority: Int = 0,
    /** Whether the stereotype is detected across the entire inheritance hierarchy. */
    val inherited: Boolean = true,
)
