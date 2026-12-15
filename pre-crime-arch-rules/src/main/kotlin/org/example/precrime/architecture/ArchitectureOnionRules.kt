package org.example.precrime.architecture

import com.tngtech.archunit.base.DescribedPredicate
import com.tngtech.archunit.core.domain.JavaClass
import com.tngtech.archunit.lang.ArchRule
import com.tngtech.archunit.lang.CompositeArchRule
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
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
 *
 * Besides the layered ring structure ([ensureOnion]), this object provides the two package-dependency rules that
 * refine it for the domain and application rings ([domainShouldNotDependOnFrameworks] and
 * [applicationShouldOnlyDependOnDomainAndLimitedSpring]); [all] bundles the three. The dependency rules are
 * written against package patterns (`..domain..`, `..application..`) and the libraries allowed in each ring, so
 * other services following the same package layout can reuse them as-is or adapt them via their parameters.
 */
object ArchitectureOnionRules {
    private const val DOMAIN_LAYER = "Domain"
    private const val APPLICATION_LAYER = "Application"
    private const val INFRASTRUCTURE_LAYER = "Infrastructure"

    private const val DOMAIN_PACKAGE = "..domain.."
    private const val APPLICATION_PACKAGE = "..application.."
    private const val JAVA_PACKAGES = "java.."
    private const val KOTLIN_PACKAGES = "kotlin.."
    private const val STEREOTYPE_PACKAGE = "org.example.precrime.stereotype.."
    private const val JETBRAINS_PACKAGES = "org.jetbrains.."
    private const val SLF4J_PACKAGES = "org.slf4j.."
    private const val SPRING_STEREOTYPE_PACKAGES = "org.springframework.stereotype.."
    private const val SPRING_TRANSACTION_PACKAGES = "org.springframework.transaction.."

    /** Packages every ring may depend on regardless of its role. */
    private val COMMON_ALLOWED_PACKAGES =
        arrayOf(
            JAVA_PACKAGES,
            KOTLIN_PACKAGES,
            STEREOTYPE_PACKAGE,
            JETBRAINS_PACKAGES,
        )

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

    /** A composite rule consisting of all onion rules in this object. */
    fun all(): ArchRule =
        CompositeArchRule
            .of(ensureOnion())
            .and(domainShouldNotDependOnFrameworks())
            .and(applicationShouldOnlyDependOnDomainAndLimitedSpring())
            .allowEmptyShould(true)

    /**
     * Classes in the domain package must not depend on anything outside the domain ring and the common
     * infrastructure-free libraries (Java, Kotlin, the stereotype annotations and JetBrains annotations) — in
     * particular, no frameworks. Services whose domain packages follow a different naming scheme, or whose domain
     * legitimately depends on further packages, can adapt this via [domainPackagePattern] and
     * [additionallyAllowedPackages].
     */
    fun domainShouldNotDependOnFrameworks(
        domainPackagePattern: String = DOMAIN_PACKAGE,
        vararg additionallyAllowedPackages: String,
    ): ArchRule =
        noClasses()
            .that()
            .resideInAPackage(domainPackagePattern)
            .should()
            .dependOnClassesThat()
            .resideOutsideOfPackages(
                *arrayOf(domainPackagePattern, *COMMON_ALLOWED_PACKAGES, *additionallyAllowedPackages),
            ).allowEmptyShould(true)

    /**
     * Classes in the application package may only depend on the application and domain rings, the common
     * libraries of [domainShouldNotDependOnFrameworks], SLF4J, and the Spring stereotype/transaction annotations
     * — no other framework or infrastructure code. Services following a different package naming scheme, or whose
     * application ring legitimately depends on further packages, can adapt this via the package patterns and
     * [additionallyAllowedPackages].
     */
    fun applicationShouldOnlyDependOnDomainAndLimitedSpring(
        applicationPackagePattern: String = APPLICATION_PACKAGE,
        domainPackagePattern: String = DOMAIN_PACKAGE,
        vararg additionallyAllowedPackages: String,
    ): ArchRule =
        noClasses()
            .that()
            .resideInAPackage(applicationPackagePattern)
            .should()
            .dependOnClassesThat()
            .resideOutsideOfPackages(
                *arrayOf(
                    applicationPackagePattern,
                    domainPackagePattern,
                    SLF4J_PACKAGES,
                    SPRING_STEREOTYPE_PACKAGES,
                    SPRING_TRANSACTION_PACKAGES,
                    *COMMON_ALLOWED_PACKAGES,
                    *additionallyAllowedPackages,
                ),
            ).allowEmptyShould(true)

    /** Ring resolution (type-level annotation wins, then the closest package marker) lives in [ringName]. */
    private fun ringPredicate(ringName: String): DescribedPredicate<JavaClass> =
        describedPredicate<JavaClass>(
            "(meta-)annotated with $ringName or residing in a package marked with $ringName",
        ) { type -> type.ringName() == ringName }
}
