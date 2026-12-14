package org.example.precrime.architecture

import com.tngtech.archunit.base.DescribedPredicate
import com.tngtech.archunit.core.domain.JavaClass
import com.tngtech.archunit.core.domain.JavaPackage
import com.tngtech.archunit.lang.ArchRule
import com.tngtech.archunit.library.Architectures.layeredArchitecture
import org.example.precrime.stereotype.ApplicationRing
import org.example.precrime.stereotype.DomainRing
import org.example.precrime.stereotype.InfrastructureRing

private const val DOMAIN_LAYER = "Domain"
private const val APPLICATION_LAYER = "Application"
private const val INFRASTRUCTURE_LAYER = "Infrastructure"

/**
 * Architectural ArchUnit rules written against the stereotype annotations in
 * [org.example.precrime.stereotype], modelled on the rule factory previously provided by jMolecules'
 * `JMoleculesArchitectureRules`.
 *
 * Kotlin has no package annotation target, so the ring annotations are applied to packages via Java
 * `package-info.java` files in the ring packages; a type in a sub-package belongs to the ring declared on its
 * closest annotated parent package. A type-level ring annotation, if present, takes precedence over the
 * package annotation.
 */
internal object ArchitectureOnionRules {
    /**
     * The simplified onion architecture: infrastructure may access application and domain, application may access
     * domain, and nothing may access infrastructure.
     */
    fun ensureOnion(): ArchRule =
        layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .withOptionalLayers(true)
            .layer(INFRASTRUCTURE_LAYER)
            .definedBy(ringPredicate(InfrastructureRing::class.java.name))
            .layer(APPLICATION_LAYER)
            .definedBy(ringPredicate(ApplicationRing::class.java.name))
            .layer(DOMAIN_LAYER)
            .definedBy(ringPredicate(DomainRing::class.java.name))
            .whereLayer(INFRASTRUCTURE_LAYER)
            .mayNotBeAccessedByAnyLayer()
            .whereLayer(APPLICATION_LAYER)
            .mayOnlyBeAccessedByLayers(INFRASTRUCTURE_LAYER)
            .whereLayer(DOMAIN_LAYER)
            .mayOnlyBeAccessedByLayers(APPLICATION_LAYER, INFRASTRUCTURE_LAYER)
}

private val onionRingNames =
    listOf(
        DomainRing::class.java.name,
        ApplicationRing::class.java.name,
        InfrastructureRing::class.java.name,
    )

/**
 * A type belongs to a ring when it (or a package it resides in, or a parent package) is (meta-)annotated with the
 * ring annotation, unless it is (meta-)annotated with a different ring.
 */
private fun ringPredicate(ringName: String): DescribedPredicate<JavaClass> {
    val otherRingNames = onionRingNames.filter { it != ringName }
    return describedPredicate<JavaClass>(
        "(meta-)annotated with $ringName or residing in a package (meta-)annotated with $ringName",
    ) { type ->
        val belongsToOtherRing =
            otherRingNames.any { type.isMetaAnnotatedWith(it) || type.inPackageAnnotatedWith(it) }
        !belongsToOtherRing && (type.isMetaAnnotatedWith(ringName) || type.inPackageAnnotatedWith(ringName))
    }
}

private fun JavaClass.inPackageAnnotatedWith(annotationName: String): Boolean {
    var pkg: JavaPackage? = getPackage()
    while (pkg != null) {
        if (pkg.isMetaAnnotatedWith(annotationName)) {
            return true
        }
        pkg = pkg.parent.orElse(null)
    }
    return false
}
