package org.example.precrime.architecture

import com.tngtech.archunit.base.DescribedPredicate
import com.tngtech.archunit.core.domain.JavaClass
import com.tngtech.archunit.core.domain.JavaPackage
import com.tngtech.archunit.lang.ArchRule
import com.tngtech.archunit.library.Architectures.layeredArchitecture
import org.example.precrime.stereotype.ApplicationRing
import org.example.precrime.stereotype.DomainRing
import org.example.precrime.stereotype.InfrastructureRing

/**
 * Architectural ArchUnit rules written against the stereotype annotations in
 * [org.example.precrime.stereotype], modelled on the rule factory previously provided by jMolecules'
 * `JMoleculesArchitectureRules`.
 *
 * Kotlin has no package annotation target, so the ring annotations cannot be placed on a Kotlin package
 * directly. Instead, each ring package declares a small Kotlin marker type annotated with the ring annotation
 * (e.g. `@DomainRing internal object DomainRingMarker`); a type in a sub-package belongs to the ring declared on
 * its closest annotated parent package. A type-level ring annotation, if present, takes precedence over the
 * package marker.
 */
object ArchitectureOnionRules {
    private const val DOMAIN_LAYER = "Domain"
    private const val APPLICATION_LAYER = "Application"
    private const val INFRASTRUCTURE_LAYER = "Infrastructure"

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

    private val onionRingNames =
        listOf(
            DomainRing::class.java.name,
            ApplicationRing::class.java.name,
            InfrastructureRing::class.java.name,
        )

    /**
     * A type belongs to the ring of its closest ring annotation: a (meta-)annotation on the type itself takes
     * precedence over a marker in its package, and a marker in a parent package applies to sub-packages only until a
     * closer package declares its own marker.
     */
    private fun ringPredicate(ringName: String): DescribedPredicate<JavaClass> =
        describedPredicate<JavaClass>(
            "(meta-)annotated with $ringName or residing in a package marked with $ringName",
        ) { type -> type.ringName() == ringName }

    private fun JavaClass.ringName(): String? {
        onionRingNames.firstOrNull { isMetaAnnotatedWith(it) }?.let { return it }

        var pkg: JavaPackage? = getPackage()
        while (pkg != null) {
            onionRingNames.firstOrNull { pkg.isMetaAnnotatedWith(it) || pkg.containsTypeAnnotatedWith(it) }?.let { return it }
            pkg = pkg.parent.orElse(null)
        }
        return null
    }

    private fun JavaPackage.containsTypeAnnotatedWith(annotationName: String): Boolean =
        classes.any { it.isMetaAnnotatedWith(annotationName) }
}
