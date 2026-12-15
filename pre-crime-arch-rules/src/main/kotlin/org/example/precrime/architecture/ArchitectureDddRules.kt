package org.example.precrime.architecture

import com.tngtech.archunit.core.domain.JavaClass
import com.tngtech.archunit.core.domain.JavaField
import com.tngtech.archunit.core.domain.JavaModifier
import com.tngtech.archunit.core.domain.JavaParameterizedType
import com.tngtech.archunit.core.domain.JavaType
import com.tngtech.archunit.lang.ArchCondition
import com.tngtech.archunit.lang.ArchRule
import com.tngtech.archunit.lang.CompositeArchRule
import com.tngtech.archunit.lang.ConditionEvents
import com.tngtech.archunit.lang.SimpleConditionEvent
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields
import org.example.precrime.stereotype.AggregateRoot
import org.example.precrime.stereotype.Entity
import org.example.precrime.stereotype.Identifiable
import org.example.precrime.stereotype.Identifier
import org.example.precrime.stereotype.Identity
import org.example.precrime.stereotype.ValueObject

/**
 * DDD ArchUnit rules written against the stereotype annotations and marker types in
 * [org.example.precrime.stereotype], modelled on the rule factory previously provided by jMolecules'
 * `JMoleculesDddRules`. The rules verify that:
 *  - aggregates and entities declare an `@Identity`,
 *  - aggregates do not reference other aggregates directly (identifier or association references instead), and
 *  - value objects and identifiers do not refer to identifiables.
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
            .and(aggregateReferencesShouldBeViaIdOrAssociation())
            .and(valueObjectsMustNotReferToIdentifiables())
            .allowEmptyShould(true)

    /** Aggregates and entities must declare a field or method (meta-)annotated with `@Identity`. */
    fun annotatedEntitiesAndAggregatesNeedToHaveAnIdentity(): ArchRule =
        classes()
            .that(describedPredicate<JavaClass>("are annotated with @AggregateRoot or @Entity") { it.isAnnotatedIdentifiable() })
            .and()
            .areNotAnnotations()
            .should(DeclaresIdentityCondition())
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
        isMetaAnnotatedWith(AggregateRoot::class.java) || isMetaAnnotatedWith(Entity::class.java)

    private fun JavaClass.isIdentifiable(): Boolean = isAnnotatedIdentifiable() || isAssignableTo(Identifiable::class.java)

    private fun JavaClass.isValueObject(): Boolean = isMetaAnnotatedWith(ValueObject::class.java)

    private fun JavaClass.isIdentifier(): Boolean = isAssignableTo(Identifier::class.java)

    /** Whether this field holds an aggregate root, directly or as a collection/map element type. */
    private fun JavaField.isAggregateReference(): Boolean {
        if (rawType.isMetaAnnotatedWith(AggregateRoot::class.java)) {
            return true
        }
        val fieldType = type
        return fieldType is JavaParameterizedType &&
            fieldType.flattenedTypeArguments().any { it.toErasure().isMetaAnnotatedWith(AggregateRoot::class.java) }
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

    private fun ownerMatches(
        description: String,
        condition: (JavaClass) -> Boolean,
    ) = describedPredicate<JavaField>(description) { field -> condition(field.owner) }
}
