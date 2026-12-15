package org.example.precrime.architecture

import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.ArchRule
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ArchitectureOnionRulesTest {
    @Test
    fun `valid onion fixtures should pass the onion rule`() {
        ArchitectureOnionRules.ensureOnion().check(importPackage(VALID_PACKAGE))
    }

    @Test
    fun `valid onion fixtures should pass all onion rules`() {
        ArchitectureOnionRules.all().check(importPackage(VALID_PACKAGE))
    }

    @Test
    fun `valid onion fixtures should pass the domain dependency rule`() {
        ArchitectureOnionRules.domainShouldNotDependOnFrameworks().check(importPackage(VALID_PACKAGE))
    }

    @Test
    fun `valid onion fixtures should pass the application dependency rule`() {
        ArchitectureOnionRules.applicationShouldOnlyDependOnDomainAndLimitedSpring().check(importPackage(VALID_PACKAGE))
    }

    @Test
    fun `domain depending on a framework should violate the domain dependency rule`() {
        assertViolates(
            ArchitectureOnionRules.domainShouldNotDependOnFrameworks(),
            importPackage(DOMAIN_DEPENDS_FRAMEWORK_PACKAGE),
            "DomainClass",
            "FrameworkClass",
        )
    }

    @Test
    fun `domain depending on application should violate the domain dependency rule`() {
        assertViolates(
            ArchitectureOnionRules.domainShouldNotDependOnFrameworks(),
            importPackage(DOMAIN_ACCESS_APPLICATION_PACKAGE),
            "DomainClass",
            "ApplicationClass",
        )
    }

    @Test
    fun `domain dependency rule should pass when the framework package is additionally allowed`() {
        ArchitectureOnionRules
            .domainShouldNotDependOnFrameworks(
                additionallyAllowedPackages =
                    arrayOf(
                        "org.example.precrime.architecture.testfixtures.onioninvalid.domaindependsframework.framework..",
                    ),
            ).check(importPackage(DOMAIN_DEPENDS_FRAMEWORK_PACKAGE))
    }

    @Test
    fun `application depending on a framework should violate the application dependency rule`() {
        assertViolates(
            ArchitectureOnionRules.applicationShouldOnlyDependOnDomainAndLimitedSpring(),
            importPackage(APPLICATION_DEPENDS_FRAMEWORK_PACKAGE),
            "ApplicationClass",
            "FrameworkClass",
        )
    }

    @Test
    fun `application depending on infrastructure should violate the application dependency rule`() {
        assertViolates(
            ArchitectureOnionRules.applicationShouldOnlyDependOnDomainAndLimitedSpring(),
            importPackage(APPLICATION_ACCESS_INFRASTRUCTURE_PACKAGE),
            "ApplicationClass",
            "InfrastructureClass",
        )
    }

    @Test
    fun `application dependency rule should pass when the framework package is additionally allowed`() {
        ArchitectureOnionRules
            .applicationShouldOnlyDependOnDomainAndLimitedSpring(
                additionallyAllowedPackages =
                    arrayOf(
                        "org.example.precrime.architecture.testfixtures.onioninvalid.applicationdependsframework.framework..",
                    ),
            ).check(importPackage(APPLICATION_DEPENDS_FRAMEWORK_PACKAGE))
    }

    @Test
    fun `domain depending on a framework should violate the composite onion rules`() {
        assertViolates(
            ArchitectureOnionRules.all(),
            importPackage(DOMAIN_DEPENDS_FRAMEWORK_PACKAGE),
            "DomainClass",
            "FrameworkClass",
        )
    }

    @Test
    fun `domain accessing application should violate the onion rule`() {
        assertViolates(
            ArchitectureOnionRules.ensureOnion(),
            importPackage(DOMAIN_ACCESS_APPLICATION_PACKAGE),
            "DomainClass",
            "ApplicationClass",
        )
    }

    @Test
    fun `domain accessing infrastructure should violate the onion rule`() {
        assertViolates(
            ArchitectureOnionRules.ensureOnion(),
            importPackage(DOMAIN_ACCESS_INFRASTRUCTURE_PACKAGE),
            "DomainClass",
            "InfrastructureClass",
        )
    }

    @Test
    fun `application accessing infrastructure should violate the onion rule`() {
        assertViolates(
            ArchitectureOnionRules.ensureOnion(),
            importPackage(APPLICATION_ACCESS_INFRASTRUCTURE_PACKAGE),
            "ApplicationClass",
            "InfrastructureClass",
        )
    }

    @Test
    fun `domain sub package accessing application should violate the onion rule`() {
        assertViolates(
            ArchitectureOnionRules.ensureOnion(),
            importPackage(DOMAIN_SUB_PACKAGE_ACCESS_APPLICATION_PACKAGE),
            "SubDomainClass",
            "ApplicationClass",
        )
    }

    @Test
    fun `type level ring annotation should take precedence over the package ring`() {
        assertViolates(
            ArchitectureOnionRules.ensureOnion(),
            importPackage(TYPE_LEVEL_PRECEDENCE_PACKAGE),
            "DomainClassReferencingMisplacedType",
            "MisplacedInfrastructureType",
        )
    }

    private fun importPackage(packageName: String): JavaClasses = ClassFileImporter().importPackages(packageName)

    private fun assertViolates(
        rule: ArchRule,
        classes: JavaClasses,
        vararg messageFragments: String,
    ) {
        val violation =
            assertFailsWith<AssertionError>("Expected rule to be violated") {
                rule.check(classes)
            }
        val message = violation.message.orEmpty()

        messageFragments.forEach { fragment ->
            assertTrue(
                message.contains(fragment),
                "Expected violation message to contain <$fragment> but was:\n$message",
            )
        }
    }

    private companion object {
        const val VALID_PACKAGE = "org.example.precrime.architecture.testfixtures.onionvalid"
        const val DOMAIN_ACCESS_APPLICATION_PACKAGE =
            "org.example.precrime.architecture.testfixtures.onioninvalid.domainaccessapplication"
        const val DOMAIN_ACCESS_INFRASTRUCTURE_PACKAGE =
            "org.example.precrime.architecture.testfixtures.onioninvalid.domainaccessinfrastructure"
        const val APPLICATION_ACCESS_INFRASTRUCTURE_PACKAGE =
            "org.example.precrime.architecture.testfixtures.onioninvalid.applicationaccessinfrastructure"
        const val DOMAIN_SUB_PACKAGE_ACCESS_APPLICATION_PACKAGE =
            "org.example.precrime.architecture.testfixtures.onioninvalid.domainaccessapplicationfromsubpackage"
        const val TYPE_LEVEL_PRECEDENCE_PACKAGE =
            "org.example.precrime.architecture.testfixtures.onioninvalid.typelevelprecedence"
        const val DOMAIN_DEPENDS_FRAMEWORK_PACKAGE =
            "org.example.precrime.architecture.testfixtures.onioninvalid.domaindependsframework"
        const val APPLICATION_DEPENDS_FRAMEWORK_PACKAGE =
            "org.example.precrime.architecture.testfixtures.onioninvalid.applicationdependsframework"
    }
}
