package org.example.precrime.architecture

import com.tngtech.archunit.core.domain.*
import com.tngtech.archunit.lang.*
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods
import org.example.precrime.stereotype.*

/**
 * DDD ArchUnit rules written against the stereotype annotations and marker types in
 * [org.example.precrime.stereotype], modelled on the rule factory previously provided by jMolecules'
 * `JMoleculesDddRules`. The rules verify that:
 *  - aggregates and entities declare an `@Identity`,
 *  - identity members are typed as [Identifier],
 *  - aggregates do not reference other aggregates directly (identifier or association references instead),
 *  - value objects and identifiers do not refer to identifiables,
 *  - value objects, identifiers and domain events are immutable,
 *  - domain event payloads do not refer to identifiables,
 *  - domain event handlers are well-formed application-service methods,
 *  - repository and domain infrastructure-service ports are interfaces, and
 *  - types carrying a class-level stereotype annotation reside in the onion ring matching that stereotype
 *    (e.g. aggregates reside in the domain ring, application services in the application ring and infrastructure
 *    services in the infrastructure ring).
 *
 * One jMolecules DDD rule has no equivalent here: "entities should be declared for use in the same aggregate"
 * relies on the generic type parameter of jMolecules' type-based `Entity<Aggregate, Id>` interface, which has no
 * annotation counterpart.
 */
object ArchitectureDddRules {
    /** A composite rule consisting of all DDD rules in this object. */
    fun all(): ArchRule =
        CompositeArchRule
            .of(annotatedEntitiesAndAggregatesNeedToHaveAnIdentity())
            .and(identityMustBeTypedAsIdentifier())
            .and(aggregateReferencesShouldBeViaIdOrAssociation())
            .and(valueObjectsMustNotReferToIdentifiables())
            .and(valueObjectsAndIdentifiersShouldBeImmutable())
            .and(domainEventsShouldBeImmutable())
            .and(domainEventsMustNotReferToIdentifiables())
            .and(domainEventHandlersShouldBeWellFormed())
            .and(repositoriesShouldBeInterfaces())
            .and(domainInfrastructureServicesShouldBeInterfaces())
            .and(stereotypedTypesShouldResideInMatchingRing())
            .allowEmptyShould(true)

    /** Aggregates and entities must declare a field or method (meta-)annotated with `@Identity`. */
    fun annotatedEntitiesAndAggregatesNeedToHaveAnIdentity(): ArchRule =
        classes()
            .that(describedPredicate<JavaClass>("are annotated with @Aggregate or @Entity") { it.isAnnotatedIdentifiable() })
            .and()
            .areNotAnnotations()
            .should(DeclaresIdentityCondition())
            .allowEmptyShould(true)

    /** Identity fields/methods on aggregates and entities must be typed as an Identifier. */
    fun identityMustBeTypedAsIdentifier(): ArchRule =
        classes()
            .that(describedPredicate<JavaClass>("are annotated with @Aggregate or @Entity") { it.isAnnotatedIdentifiable() })
            .and()
            .areNotAnnotations()
            .should(IdentityTypeCondition())
            .allowEmptyShould(true)

    /** Aggregates must not reference other aggregates directly; use identifier or association references instead. */
    fun aggregateReferencesShouldBeViaIdOrAssociation(): ArchRule =
        fields()
            .that(nonSyntheticNonStaticField())
            .and(ownerMatches("are declared in an identifiable type") { it.isIdentifiable() })
            .and(describedPredicate<JavaField>("refer to an aggregate root") { it.isAggregateReference() })
            .should(AggregateReferenceCondition())
            .allowEmptyShould(true)

    /** Value objects and identifiers must not refer to identifiables. */
    fun valueObjectsMustNotReferToIdentifiables(): ArchRule =
        fields()
            .that(nonSyntheticNonStaticField())
            .and(ownerMatches("are declared in a value object or identifier") { it.isValueObject() || it.isIdentifier() })
            .should(ValueObjectFieldCondition())
            .allowEmptyShould(true)

    /** Value objects and identifiers must be immutable (no non-static, non-synthetic non-final fields). */
    fun valueObjectsAndIdentifiersShouldBeImmutable(): ArchRule =
        classes()
            .that(describedPredicate<JavaClass>("are a value object or identifier") { it.isValueObject() || it.isIdentifier() })
            .and()
            .areNotAnnotations()
            .and()
            .areNotEnums()
            .should(ImmutableTypeCondition("Value objects and identifiers"))
            .allowEmptyShould(true)

    /** Domain events must be immutable facts. */
    fun domainEventsShouldBeImmutable(): ArchRule =
        classes()
            .that(describedPredicate<JavaClass>("are annotated with @DomainEvent") { it.isMetaAnnotatedWith(DomainEvent::class.java) })
            .and()
            .areNotAnnotations()
            .should(ImmutableTypeCondition("Domain events"))
            .allowEmptyShould(true)

    /** Domain events must not reference aggregates or entities; carry identifiers/value objects instead. */
    fun domainEventsMustNotReferToIdentifiables(): ArchRule =
        fields()
            .that(nonSyntheticNonStaticField())
            .and(ownerMatches("are declared in a domain event") { it.isMetaAnnotatedWith(DomainEvent::class.java) })
            .should(EventPayloadCondition())
            .allowEmptyShould(true)

    /** Domain event handlers must be declared on application services, take one domain event, and return void. */
    fun domainEventHandlersShouldBeWellFormed(): ArchRule =
        methods()
            .that(
                describedPredicate<JavaMethod>("are annotated with @DomainEventHandler") {
                    it.isMetaAnnotatedWith(DomainEventHandler::class.java)
                },
            ).should(DomainEventHandlerCondition())
            .allowEmptyShould(true)

    /** Repository ports must be interfaces. */
    fun repositoriesShouldBeInterfaces(): ArchRule =
        classes()
            .that(describedPredicate<JavaClass>("are annotated with @Repository") { it.isMetaAnnotatedWith(Repository::class.java) })
            .should(InterfaceStereotypeCondition("@Repository"))
            .allowEmptyShould(true)

    /** Domain infrastructure-service ports must be interfaces. */
    fun domainInfrastructureServicesShouldBeInterfaces(): ArchRule =
        classes()
            .that(
                describedPredicate<JavaClass>("are annotated with @InfrastructureService") {
                    it.isMetaAnnotatedWith(InfrastructureService::class.java)
                },
            ).should(InterfaceStereotypeCondition("@InfrastructureService"))
            .allowEmptyShould(true)

    /**
     * Types (meta-)annotated with a class-level stereotype must reside in the onion ring matching that stereotype:
     * domain stereotypes (`@Aggregate`, `@Entity`, `@ValueObject`, `@DomainEvent`, `@Externalized`, `@Repository`,
     * `@Factory`, `@DomainService`, `@InfrastructureService`) in the domain ring, `@ApplicationService` in the
     * application ring. Ring membership is resolved exactly as in [ArchitectureOnionRules] (see [ringName]): a
     * type-level ring annotation wins over the closest package marker, and a package marker covers its sub-packages.
     * A stereotyped type in no ring at all (no applicable marker) also violates this rule. Field- and function-level
     * stereotypes (`@Identity`, `@Association`, `@DomainEventHandler`, `@DomainEventPublisher`) are deliberately
     * not ring-bound, as they legitimately occur on members of types in several rings.
     */
    fun stereotypedTypesShouldResideInMatchingRing(): ArchRule =
        classes()
            .that(describedPredicate<JavaClass>("are annotated with a ring-bound stereotype") { it.hasRingBoundStereotype() })
            .and()
            .areNotAnnotations()
            .should(StereotypeRingCondition())
            .allowEmptyShould(true)

    /** The ring each class-level stereotype annotation belongs to, keyed by stereotype annotation (fully-qualified). */
    private val stereotypeRings: Map<String, String> =
        mapOf(
            Aggregate::class.java.name to DomainRing::class.java.name,
            Entity::class.java.name to DomainRing::class.java.name,
            ValueObject::class.java.name to DomainRing::class.java.name,
            DomainEvent::class.java.name to DomainRing::class.java.name,
            Externalized::class.java.name to DomainRing::class.java.name,
            Repository::class.java.name to DomainRing::class.java.name,
            Factory::class.java.name to DomainRing::class.java.name,
            DomainService::class.java.name to DomainRing::class.java.name,
            ApplicationService::class.java.name to ApplicationRing::class.java.name,
            InfrastructureService::class.java.name to DomainRing::class.java.name,
        )

    private class DeclaresIdentityCondition :
        ArchCondition<JavaClass>("declare a field or method (meta-)annotated with @${Identity::class.simpleName}") {
        override fun check(
            item: JavaClass,
            events: ConditionEvents,
        ) {
            val identityDeclared =
                item.allFields.any { it.isMetaAnnotatedWith(Identity::class.java) } ||
                    item.allMethods.any { it.isMetaAnnotatedWith(Identity::class.java) }
            if (!identityDeclared) {
                events.add(
                    SimpleConditionEvent.violated(
                        item,
                        "Type ${item.abbreviatedName()} must declare a field or a method annotated with @${Identity::class.simpleName}!",
                    ),
                )
            }
        }
    }

    private class IdentityTypeCondition :
        ArchCondition<JavaClass>("have @${Identity::class.simpleName} members typed as ${Identifier::class.simpleName}") {
        override fun check(
            item: JavaClass,
            events: ConditionEvents,
        ) {
            item.allFields
                .filter { it.isMetaAnnotatedWith(Identity::class.java) }
                .forEach { field ->
                    val rawType = field.rawType
                    val identifierTyped =
                        rawType.isAssignableTo(Identifier::class.java) || field.hasMangledIdentifierAccessor()
                    if (!identifierTyped) {
                        events.add(
                            SimpleConditionEvent.violated(
                                item,
                                "Identity field ${item.abbreviatedName()}.${field.name} must be typed as ${Identifier::class.simpleName} " +
                                    "but is ${rawType.abbreviatedName()}",
                            ),
                        )
                    }
                }
            item.allMethods
                .filter { it.isMetaAnnotatedWith(Identity::class.java) }
                .forEach { method ->
                    if (!method.rawReturnType.isAssignableTo(Identifier::class.java)) {
                        events.add(
                            SimpleConditionEvent.violated(
                                item,
                                "Identity method ${item.abbreviatedName()}.${method.name}() must return ${Identifier::class.simpleName} " +
                                    "but returns ${method.rawReturnType.abbreviatedName()}",
                            ),
                        )
                    }
                }
        }
    }

    private class AggregateReferenceCondition :
        ArchCondition<JavaField>("use an identifier reference or Association instead of referencing an aggregate root") {
        override fun check(
            item: JavaField,
            events: ConditionEvents,
        ) {
            events.add(
                SimpleConditionEvent.violated(
                    item,
                    "Field ${item.owner.abbreviatedName()}.${item.name} refers to an aggregate root " +
                        "(${item.rawType.abbreviatedName()}). Rather use an identifier reference or Association!",
                ),
            )
        }
    }

    private class ImmutableTypeCondition(
        private val subject: String,
    ) : ArchCondition<JavaClass>("be immutable (have only final instance fields)") {
        override fun check(
            item: JavaClass,
            events: ConditionEvents,
        ) {
            item.fields
                .filter { !it.modifiers.contains(JavaModifier.STATIC) && !it.modifiers.contains(JavaModifier.SYNTHETIC) }
                .filter { !it.modifiers.contains(JavaModifier.FINAL) }
                .forEach { field ->
                    events.add(
                        SimpleConditionEvent.violated(
                            item,
                            "$subject must be immutable, but ${item.abbreviatedName()}.${field.name} is not final",
                        ),
                    )
                }
        }
    }

    private class EventPayloadCondition :
        ArchCondition<JavaField>("not refer to identifiables (use identifiers or value objects instead)") {
        override fun check(
            item: JavaField,
            events: ConditionEvents,
        ) {
            val identifiableTypes = item.referencedIdentifiableTypes()
            identifiableTypes.forEach { type ->
                events.add(
                    SimpleConditionEvent.violated(
                        item,
                        "Domain event field ${item.owner.abbreviatedName()}.${item.name} refers to identifiable " +
                            "${type.abbreviatedName()}; use an identifier or value object instead",
                    ),
                )
            }
        }
    }

    private class DomainEventHandlerCondition :
        ArchCondition<JavaMethod>("be declared on an application service, take one domain event, and return void") {
        override fun check(
            item: JavaMethod,
            events: ConditionEvents,
        ) {
            val owner = item.owner
            if (!owner.isMetaAnnotatedWith(ApplicationService::class.java)) {
                events.add(
                    SimpleConditionEvent.violated(
                        item,
                        "Method ${owner.abbreviatedName()}.${item.name}(..) is annotated with " +
                            "@${DomainEventHandler::class.simpleName} but is not declared on an " +
                            "@${ApplicationService::class.simpleName}",
                    ),
                )
            }
            val parameters = item.rawParameterTypes
            if (parameters.size != 1) {
                events.add(
                    SimpleConditionEvent.violated(
                        item,
                        "Method ${owner.abbreviatedName()}.${item.name}(..) must declare exactly one domain event parameter but declares ${parameters.size}",
                    ),
                )
            } else {
                val parameterType = parameters.single()
                if (!parameterType.isMetaAnnotatedWith(DomainEvent::class.java)) {
                    events.add(
                        SimpleConditionEvent.violated(
                            item,
                            "Method ${owner.abbreviatedName()}.${item.name}(..) parameter must be annotated with " +
                                "@${DomainEvent::class.simpleName} but is ${parameterType.abbreviatedName()}",
                        ),
                    )
                }
            }
            val returnType = item.rawReturnType
            if (returnType.name != "void" && returnType.name != "kotlin.Unit") {
                events.add(
                    SimpleConditionEvent.violated(
                        item,
                        "Method ${owner.abbreviatedName()}.${item.name}(..) must return void but returns ${returnType.abbreviatedName()}",
                    ),
                )
            }
        }
    }

    private class InterfaceStereotypeCondition(
        private val stereotype: String,
    ) : ArchCondition<JavaClass>("be an interface") {
        override fun check(
            item: JavaClass,
            events: ConditionEvents,
        ) {
            if (!item.isInterface) {
                events.add(
                    SimpleConditionEvent.violated(
                        item,
                        "$stereotype type ${item.abbreviatedName()} must be an interface but is a concrete type",
                    ),
                )
            }
        }
    }

    private class StereotypeRingCondition :
        ArchCondition<JavaClass>("reside in the onion ring matching their stereotype annotation") {
        override fun check(
            item: JavaClass,
            events: ConditionEvents,
        ) {
            // Group the mismatched stereotypes by their expected ring so that, e.g., an aggregate root (which is
            // meta-annotated with both @Aggregate and @Entity) yields a single violation naming both.
            val mismatchesByExpectedRing =
                stereotypeRings
                    .filterKeys { item.isMetaAnnotatedWith(it) }
                    .filterValues { it != item.ringName() }
                    .entries
                    .groupBy({ it.value }, { it.key })

            val actualRing = item.ringName()?.let { "${it.ringDisplayName()} ring" } ?: "no onion ring at all"

            mismatchesByExpectedRing.forEach { (expectedRing, stereotypes) ->
                val stereotypeNames = stereotypes.joinToString(", ") { "@${it.substringAfterLast('.')}" }
                events.add(
                    SimpleConditionEvent.violated(
                        item,
                        "Type ${item.abbreviatedName()} is annotated with $stereotypeNames but defined in " +
                            "$actualRing instead of the ${expectedRing.ringDisplayName()} ring!",
                    ),
                )
            }
        }
    }

    private class ValueObjectFieldCondition : ArchCondition<JavaField>("not refer to identifiables") {
        override fun check(
            item: JavaField,
            events: ConditionEvents,
        ) {
            if (item.rawType.isIdentifiable()) {
                events.add(
                    SimpleConditionEvent.violated(
                        item,
                        "Field ${item.owner.abbreviatedName()}.${item.name} refers to identifiable ${item.rawType.abbreviatedName()}",
                    ),
                )
            }
        }
    }

    /** A type is an identifiable when it is annotated as an aggregate root/entity or implements [Identifiable]. */
    private fun JavaClass.isAnnotatedIdentifiable(): Boolean =
        isMetaAnnotatedWith(Aggregate::class.java) || isMetaAnnotatedWith(Entity::class.java)

    private fun JavaClass.isIdentifiable(): Boolean = isAnnotatedIdentifiable() || isAssignableTo(Identifiable::class.java)

    /** Whether this type carries any of the ring-bound stereotypes of [stereotypedTypesShouldResideInMatchingRing]. */
    private fun JavaClass.hasRingBoundStereotype(): Boolean = stereotypeRings.keys.any { isMetaAnnotatedWith(it) }

    /** `…DomainRing` -> `Domain`, `…ApplicationRing` -> `Application`, etc. */
    private fun String.ringDisplayName(): String = substringAfterLast('.').removeSuffix("Ring")

    private fun JavaClass.isValueObject(): Boolean = isMetaAnnotatedWith(ValueObject::class.java)

    private fun JavaClass.isIdentifier(): Boolean = isAssignableTo(Identifier::class.java)

    /** Whether this field holds an aggregate root, directly or as a collection/map element type. */
    private fun JavaField.isAggregateReference(): Boolean {
        if (rawType.isMetaAnnotatedWith(Aggregate::class.java)) {
            return true
        }
        val fieldType = type
        return fieldType is JavaParameterizedType &&
            fieldType.flattenedTypeArguments().any { it.toErasure().isMetaAnnotatedWith(Aggregate::class.java) }
    }

    /** Identifiable types referenced by this field, directly or as collection/map element types. */
    private fun JavaField.referencedIdentifiableTypes(): List<JavaClass> {
        val candidates =
            when (val fieldType = type) {
                is JavaParameterizedType -> fieldType.flattenedTypeArguments().map { it.toErasure() }
                else -> listOf(rawType)
            }
        return candidates.filter { it.isIdentifiable() }
    }

    private fun JavaParameterizedType.flattenedTypeArguments(): List<JavaType> {
        val raw = toErasure()
        val unwrap =
            raw.isAssignableTo(Collection::class.java) || raw.isAssignableTo(Map::class.java)
        return actualTypeArguments.flatMap { argument ->
            if (unwrap && argument is JavaParameterizedType) argument.flattenedTypeArguments() else listOf(argument)
        }
    }

    private fun nonSyntheticNonStaticField() =
        describedPredicate<JavaField>("are non-synthetic, non-static fields") { field ->
            !field.modifiers.contains(JavaModifier.STATIC) && !field.modifiers.contains(JavaModifier.SYNTHETIC)
        }

    /**
     * Kotlin inline value classes are erased at runtime (e.g. an Identifier-typed field becomes UUID/long),
     * but Kotlin keeps the value-class type in mangled accessor names like getId-ZTI6LTA(). When such a mangled
     * accessor exists, the declared Kotlin type is an inline value class; we accept it as the identifier type check
     * cannot be resolved from erased bytecode alone.
     */
    private fun JavaField.hasMangledIdentifierAccessor(): Boolean {
        val cap = name.replaceFirstChar { it.uppercase() }
        return owner.methods.any { method ->
            method.name.startsWith("get$cap-") || method.name.startsWith("is$cap-")
        }
    }

    private fun ownerMatches(
        description: String,
        condition: (JavaClass) -> Boolean,
    ) = describedPredicate<JavaField>(description) { field -> condition(field.owner) }
}
