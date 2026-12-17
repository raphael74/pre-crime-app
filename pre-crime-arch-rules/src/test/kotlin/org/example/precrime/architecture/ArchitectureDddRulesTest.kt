package org.example.precrime.architecture

import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.ArchRule
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ArchitectureDddRulesTest {
    @Test
    fun `valid fixtures should pass all ddd rules`() {
        ArchitectureDddRules.all().check(importPackage(VALID_PACKAGE))
    }

    @Test
    fun `valid fixtures should pass the identity rule`() {
        ArchitectureDddRules
            .annotatedEntitiesAndAggregatesNeedToHaveAnIdentity()
            .check(importPackage(VALID_PACKAGE))
    }

    @Test
    fun `valid fixtures should pass the aggregate reference rule`() {
        ArchitectureDddRules
            .aggregateReferencesShouldBeViaIdOrAssociation()
            .check(importPackage(VALID_PACKAGE))
    }

    @Test
    fun `valid fixtures should pass the value object rule`() {
        ArchitectureDddRules
            .valueObjectsMustNotReferToIdentifiables()
            .check(importPackage(VALID_PACKAGE))
    }

    @Test
    fun `valid fixtures should pass the ring rule`() {
        ArchitectureDddRules
            .stereotypedTypesShouldResideInMatchingRing()
            .check(importPackage(VALID_PACKAGE))
    }

    @Test
    fun `valid fixtures should pass identity type, immutability, event and port rules`() {
        ArchitectureDddRules.identityMustBeTypedAsIdentifier().check(importPackage(VALID_PACKAGE))
        ArchitectureDddRules.valueObjectsAndIdentifiersShouldBeImmutable().check(importPackage(VALID_PACKAGE))
        ArchitectureDddRules.domainEventsShouldBeImmutable().check(importPackage(VALID_PACKAGE))
        ArchitectureDddRules.domainEventsMustNotReferToIdentifiables().check(importPackage(VALID_PACKAGE))
        ArchitectureDddRules.domainEventHandlersShouldBeWellFormed().check(importPackage(VALID_PACKAGE))
        ArchitectureDddRules.repositoriesShouldBeInterfaces().check(importPackage(VALID_PACKAGE))
        ArchitectureDddRules.domainInfrastructureServicesShouldBeInterfaces().check(importPackage(VALID_PACKAGE))
    }

    @Test
    fun `ring-valid fixtures should pass the ring rule`() {
        ArchitectureDddRules
            .stereotypedTypesShouldResideInMatchingRing()
            .check(importPackage(VALID_RING_PACKAGE))
    }

    @Test
    fun `ring-valid fixtures should pass all ddd rules`() {
        ArchitectureDddRules.all().check(importPackage(VALID_RING_PACKAGE))
    }

    @Test
    fun `aggregate and entity without identity should violate the identity rule`() {
        assertViolates(
            ArchitectureDddRules.annotatedEntitiesAndAggregatesNeedToHaveAnIdentity(),
            importPackage(INVALID_IDENTITY_PACKAGE),
            "NoIdentityAggregate",
            "NoIdentityEntity",
            "must declare a field or a method annotated with @Identity",
        )
    }

    @Test
    fun `identity members not typed as Identifier should violate the identity type rule`() {
        assertViolates(
            ArchitectureDddRules.identityMustBeTypedAsIdentifier(),
            importPackage(INVALID_IDENTITY_TYPE_PACKAGE),
            "StringIdAggregate.id",
            "StringIdEntity.id",
            "StringMethodIdAggregate.id()",
            "must be typed as Identifier",
        )
    }

    @Test
    fun `aggregate and entity without identity should violate the composite rule`() {
        assertViolates(
            ArchitectureDddRules.all(),
            importPackage(INVALID_IDENTITY_PACKAGE),
            "NoIdentityAggregate",
            "NoIdentityEntity",
        )
    }

    @Test
    fun `direct aggregate references should violate the aggregate reference rule`() {
        assertViolates(
            ArchitectureDddRules.aggregateReferencesShouldBeViaIdOrAssociation(),
            importPackage(INVALID_AGGREGATE_REFERENCE_PACKAGE),
            "DirectReferenceAggregate.referenced",
            "CollectionReferenceAggregate.referenced",
            "NestedCollectionReferenceAggregate.referenced",
            "MapReferenceAggregate.referencedByName",
            "EntityReferencingAggregate.referenced",
            "PlainIdentifiableReferencingAggregate.referenced",
            "Rather use an identifier reference or Association",
        )
    }

    @Test
    fun `stereotyped types in the wrong ring should violate the ring rule`() {
        assertViolates(
            ArchitectureDddRules.stereotypedTypesShouldResideInMatchingRing(),
            importPackage(INVALID_RING_PACKAGE),
            // Domain stereotypes (including @InfrastructureService) declared in the application ring
            "AggregateInApplicationRing",
            "EntityInApplicationRing",
            "ValueObjectInApplicationRing",
            "DomainEventInApplicationRing",
            "ExternalizedEventInApplicationRing",
            "RepositoryInApplicationRing",
            "FactoryInApplicationRing",
            "DomainServiceInApplicationRing",
            "InfrastructureServiceInApplicationRing",
            "instead of the Domain ring",
            // Application stereotype declared in the domain and infrastructure rings
            "ApplicationServiceInDomainRing",
            "ApplicationServiceInInfrastructureRing",
            // Infrastructure service declared in the infrastructure ring
            "InfrastructureServiceInInfrastructureRing",
            // Domain stereotypes declared in the infrastructure ring
            "AggregateInInfrastructureRing",
            "DomainServiceInInfrastructureRing",
            // Type-level ring annotation takes precedence over the package marker
            "TypeLevelMisplacedAggregate",
            // Stereotyped types without any ring marker
            "AggregateWithoutRing",
            "ApplicationServiceWithoutRing",
            "InfrastructureServiceWithoutRing",
            "no onion ring at all",
        )
    }

    @Test
    fun `stereotyped types in the wrong ring should violate the composite rule`() {
        assertViolates(
            ArchitectureDddRules.all(),
            importPackage(INVALID_RING_PACKAGE),
            "AggregateInApplicationRing",
            "ApplicationServiceInDomainRing",
            "no onion ring at all",
        )
    }

    @Test
    fun `value objects and identifiers referring to identifiables should violate the value object rule`() {
        assertViolates(
            ArchitectureDddRules.valueObjectsMustNotReferToIdentifiables(),
            importPackage(INVALID_VALUE_OBJECT_PACKAGE),
            "ValueObjectReferencingAggregate.aggregate",
            "ValueObjectReferencingEntity.entity",
            "ValueObjectReferencingIdentifiable.target",
            "IdentifierReferencingAggregate.aggregate",
            "refers to identifiable",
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
        const val VALID_PACKAGE = "org.example.precrime.architecture.testfixtures.valid"
        const val INVALID_IDENTITY_PACKAGE = "org.example.precrime.architecture.testfixtures.invalididentity"
        const val INVALID_AGGREGATE_REFERENCE_PACKAGE =
            "org.example.precrime.architecture.testfixtures.invalidaggregatereference"
        const val INVALID_VALUE_OBJECT_PACKAGE =
            "org.example.precrime.architecture.testfixtures.invalidvalueobject"
        const val VALID_RING_PACKAGE = "org.example.precrime.architecture.testfixtures.ringvalid"
        const val INVALID_RING_PACKAGE = "org.example.precrime.architecture.testfixtures.invalidring"
        const val INVALID_IDENTITY_TYPE_PACKAGE =
            "org.example.precrime.architecture.testfixtures.invalididentitytype"
    }
}
