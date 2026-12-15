package org.example.precrime

import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.junit.AnalyzeClasses
import com.tngtech.archunit.junit.ArchTest
import com.tngtech.archunit.lang.ArchRule
import org.example.precrime.architecture.ArchitectureDddRules
import org.example.precrime.architecture.ArchitectureOnionRules

/**
 * Architectural rules for this application, delegating to the rule factories in
 * [org.example.precrime.architecture] the way the previous setup delegated to jMolecules'
 * `JMoleculesDddRules` and `JMoleculesArchitectureRules`:
 *  - [ArchitectureDddRules] verifies the DDD usage of the stereotype annotations (including that stereotyped types
 *    reside in the onion ring matching their stereotype), and
 *  - [ArchitectureOnionRules] enforces the simplified onion (three-ring) dependency structure, including which
 *    packages the domain and application packages may depend on.
 */
@AnalyzeClasses(
    packages = ["org.example.precrime"],
    importOptions = [ImportOption.DoNotIncludeTests::class],
)
internal class ArchitectureTest {
    @ArchTest
    val ddd: ArchRule = ArchitectureDddRules.all()

    @ArchTest
    val onion: ArchRule = ArchitectureOnionRules.ensureOnion()

    @ArchTest
    val domainShouldNotDependOnFrameworks: ArchRule = ArchitectureOnionRules.domainShouldNotDependOnFrameworks()

    @ArchTest
    val applicationShouldOnlyDependOnDomainAndLimitedSpring: ArchRule =
        ArchitectureOnionRules.applicationShouldOnlyDependOnDomainAndLimitedSpring()
}
