package org.example.precrime

import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.junit.AnalyzeClasses
import com.tngtech.archunit.junit.ArchTest
import com.tngtech.archunit.lang.ArchRule
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.example.precrime.architecture.ArchitectureDddRules
import org.example.precrime.architecture.ArchitectureOnionRules

/**
 * Architectural rules for this application, delegating to the rule factories in
 * [org.example.precrime.architecture] the way the previous setup delegated to jMolecules'
 * `JMoleculesDddRules` and `JMoleculesArchitectureRules`:
 *  - [ArchitectureDddRules] verifies the DDD usage of the stereotype annotations, and
 *  - [ArchitectureOnionRules] enforces the simplified onion (three-ring) dependency structure.
 *
 * The two additional rules below define which packages the domain and application packages may depend on.
 */
@AnalyzeClasses(
    packages = ["org.example.precrime"],
    importOptions = [ImportOption.DoNotIncludeTests::class],
)
internal class ArchitectureTest {
    companion object {
        private const val DOMAIN_PACKAGE = "..domain.."
        private const val APPLICATION_PACKAGE = "..application.."
        private const val JAVA_PACKAGES = "java.."
        private const val KOTLIN_PACKAGES = "kotlin.."
        private const val STEREOTYPE_PACKAGE = "org.example.precrime.stereotype.."
        private const val JETBRAINS_PACKAGES = "org.jetbrains.."
        private const val SLF4J_PACKAGES = "org.slf4j.."
        private const val SPRING_STEREOTYPE_PACKAGES = "org.springframework.stereotype.."
        private const val SPRING_TRANSACTION_PACKAGES = "org.springframework.transaction.."

        private val COMMON_ALLOWED_PACKAGES =
            arrayOf(
                JAVA_PACKAGES,
                KOTLIN_PACKAGES,
                STEREOTYPE_PACKAGE,
                JETBRAINS_PACKAGES,
            )

        private val DOMAIN_ALLOWED_PACKAGES =
            arrayOf(
                DOMAIN_PACKAGE,
                *COMMON_ALLOWED_PACKAGES,
            )

        private val APPLICATION_ALLOWED_PACKAGES =
            arrayOf(
                APPLICATION_PACKAGE,
                DOMAIN_PACKAGE,
                SLF4J_PACKAGES,
                SPRING_STEREOTYPE_PACKAGES,
                SPRING_TRANSACTION_PACKAGES,
                *COMMON_ALLOWED_PACKAGES,
            )
    }

    @ArchTest
    val ddd: ArchRule = ArchitectureDddRules.all()

    @ArchTest
    val onion: ArchRule = ArchitectureOnionRules.ensureOnion()

    @ArchTest
    val domainShouldNotDependOnFrameworks: ArchRule =
        noClasses()
            .that()
            .resideInAPackage(DOMAIN_PACKAGE)
            .should()
            .dependOnClassesThat()
            .resideOutsideOfPackages(*DOMAIN_ALLOWED_PACKAGES)

    @ArchTest
    val applicationShouldOnlyDependOnDomainAndLimitedSpring: ArchRule =
        noClasses()
            .that()
            .resideInAPackage(APPLICATION_PACKAGE)
            .should()
            .dependOnClassesThat()
            .resideOutsideOfPackages(*APPLICATION_ALLOWED_PACKAGES)
}
