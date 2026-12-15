package org.example.precrime.stereotype

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StereotypeAnnotationTest {
    @Test
    fun `aggregate should be meta annotated with entity`() {
        assertNotNull(Aggregate::class.java.getAnnotation(Entity::class.java))
    }

    @Test
    fun `stereotype priorities should reflect the intended ordering`() {
        val expectedPriorities =
            mapOf<Class<*>, Int>(
                Aggregate::class.java to 0,
                Entity::class.java to 10,
                Identifiable::class.java to 20,
                ValueObject::class.java to 30,
                Association::class.java to 0,
                DomainEvent::class.java to 0,
                DomainEventHandler::class.java to 0,
                DomainEventPublisher::class.java to 0,
                Externalized::class.java to 0,
                Factory::class.java to 0,
                Identity::class.java to 0,
                Identifier::class.java to 0,
                Repository::class.java to 0,
                ApplicationService::class.java to 0,
                DomainService::class.java to 0,
                InfrastructureService::class.java to 0,
            )

        expectedPriorities.forEach { (type, expectedPriority) ->
            val stereotype = type.getAnnotation(Stereotype::class.java)
            assertNotNull(stereotype, "${type.simpleName} should be meta annotated with @Stereotype")
            assertEquals(expectedPriority, stereotype.priority, "${type.simpleName} priority")
        }
    }

    @Test
    fun `lower priority value should imply higher precedence`() {
        fun priority(type: Class<*>): Int = type.getAnnotation(Stereotype::class.java).priority

        assertTrue(priority(Aggregate::class.java) < priority(Entity::class.java))
        assertTrue(priority(Entity::class.java) < priority(Identifiable::class.java))
        assertTrue(priority(Identifiable::class.java) < priority(ValueObject::class.java))
    }

    @Test
    fun `ring annotations should not be meta annotated with stereotype`() {
        assertNull(DomainRing::class.java.getAnnotation(Stereotype::class.java))
        assertNull(ApplicationRing::class.java.getAnnotation(Stereotype::class.java))
        assertNull(InfrastructureRing::class.java.getAnnotation(Stereotype::class.java))
    }

    @Test
    fun `stereotype meta annotation itself should carry the default values`() {
        val stereotype = DefaultStereotyped::class.java.getAnnotation(Stereotype::class.java)

        assertNotNull(stereotype)
        assertEquals("", stereotype.value)
        assertEquals("", stereotype.name)
        assertEquals("", stereotype.id)
        assertEquals(0, stereotype.groups.size)
        assertEquals(5, stereotype.priority)
        assertTrue(stereotype.inherited)
    }

    @Test
    fun `custom stereotype values should be retained on a meta annotation`() {
        val stereotype = CustomAggregate::class.java.getAnnotation(Stereotype::class.java)

        assertNotNull(stereotype)
        assertEquals("custom", stereotype.value)
        assertEquals("custom-name", stereotype.name)
        assertEquals("custom-id", stereotype.id)
        assertEquals(listOf("group-a", "group-b"), stereotype.groups.toList())
        assertEquals(7, stereotype.priority)
        assertFalse(stereotype.inherited)
    }

    @Test
    fun `annotation classes should use runtime retention`() {
        val annotationTypes =
            listOf(
                Aggregate::class.java,
                ApplicationRing::class.java,
                ApplicationService::class.java,
                Association::class.java,
                DomainEvent::class.java,
                DomainEventHandler::class.java,
                DomainEventPublisher::class.java,
                DomainRing::class.java,
                DomainService::class.java,
                Entity::class.java,
                Externalized::class.java,
                Factory::class.java,
                Identity::class.java,
                InfrastructureRing::class.java,
                InfrastructureService::class.java,
                Repository::class.java,
                Stereotype::class.java,
                ValueObject::class.java,
            )

        annotationTypes.forEach { type ->
            val retention = type.getAnnotation(kotlin.annotation.Retention::class.java)
            assertNotNull(retention, "${type.simpleName} should declare @Retention")
            assertEquals(
                AnnotationRetention.RUNTIME,
                retention.value,
                "${type.simpleName} retention",
            )
        }
    }

    @Test
    fun `annotation classes should be documented`() {
        val annotationTypes =
            listOf(
                Aggregate::class.java,
                ApplicationService::class.java,
                Association::class.java,
                DomainEvent::class.java,
                DomainRing::class.java,
                DomainService::class.java,
                Entity::class.java,
                Identity::class.java,
                InfrastructureService::class.java,
                Stereotype::class.java,
                ValueObject::class.java,
            )

        annotationTypes.forEach { type ->
            assertNotNull(
                type.getAnnotation(kotlin.annotation.MustBeDocumented::class.java),
                "${type.simpleName} should be meta annotated with @MustBeDocumented",
            )
        }
    }

    @Test
    fun `class level annotations should target classes and annotation classes`() {
        val expectedTargets =
            setOf(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)

        listOf(
            Aggregate::class.java,
            ApplicationService::class.java,
            DomainEvent::class.java,
            DomainRing::class.java,
            DomainService::class.java,
            Entity::class.java,
            InfrastructureService::class.java,
            ValueObject::class.java,
        ).forEach { type ->
            val target = type.getAnnotation(kotlin.annotation.Target::class.java)
            assertNotNull(target, "${type.simpleName} should declare @Target")
            assertEquals(expectedTargets, target.allowedTargets.toSet(), "${type.simpleName} targets")
        }
    }

    @Test
    fun `field and function annotations should target fields functions and annotation classes`() {
        val expectedTargets =
            setOf(
                AnnotationTarget.FIELD,
                AnnotationTarget.FUNCTION,
                AnnotationTarget.ANNOTATION_CLASS,
            )

        listOf(Identity::class.java, Association::class.java).forEach { type ->
            val target = type.getAnnotation(kotlin.annotation.Target::class.java)
            assertNotNull(target, "${type.simpleName} should declare @Target")
            assertEquals(expectedTargets, target.allowedTargets.toSet(), "${type.simpleName} targets")
        }
    }

    @Test
    fun `function level annotations should target functions and annotation classes`() {
        val expectedTargets =
            setOf(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)

        listOf(DomainEventHandler::class.java, DomainEventPublisher::class.java).forEach { type ->
            val target = type.getAnnotation(kotlin.annotation.Target::class.java)
            assertNotNull(target, "${type.simpleName} should declare @Target")
            assertEquals(expectedTargets, target.allowedTargets.toSet(), "${type.simpleName} targets")
        }
    }

    @Test
    fun `domain event annotation should default namespace and name to empty strings`() {
        val annotation = DefaultedEvent::class.java.getAnnotation(DomainEvent::class.java)

        assertNotNull(annotation)
        assertEquals("", annotation.namespace)
        assertEquals("", annotation.name)
    }

    @Test
    fun `domain event annotation should retain custom namespace and name`() {
        val annotation = CustomEvent::class.java.getAnnotation(DomainEvent::class.java)

        assertNotNull(annotation)
        assertEquals("order", annotation.namespace)
        assertEquals("OrderPlaced", annotation.name)
    }

    @Test
    fun `association annotation should default aggregate type to void`() {
        val field = AssociatedFixture::class.java.getDeclaredField("reference")
        val annotation = field.getAnnotation(Association::class.java)

        assertNotNull(annotation)
        assertEquals(Void::class, annotation.aggregateType)
    }

    @Test
    fun `association annotation should retain the custom aggregate type`() {
        val field = AssociatedFixture::class.java.getDeclaredField("customReference")
        val annotation = field.getAnnotation(Association::class.java)

        assertNotNull(annotation)
        assertEquals(SampleAggregate::class, annotation.aggregateType)
    }

    @Test
    fun `identity annotation should be present on the annotated field`() {
        val field = SampleAggregate::class.java.getDeclaredField("identifier")

        assertNotNull(field.getAnnotation(Identity::class.java))
    }

    @Test
    fun `domain event handler annotation should be present on the annotated function`() {
        val withDefaults = EventHandlingFixture::class.java.getMethod("handleWithDefaults")
        val withCustomValues = EventHandlingFixture::class.java.getMethod("handleWithCustomValues")

        val defaultAnnotation = withDefaults.getAnnotation(DomainEventHandler::class.java)
        assertNotNull(defaultAnnotation)
        assertEquals("", defaultAnnotation.namespace)
        assertEquals("", defaultAnnotation.name)

        val customAnnotation = withCustomValues.getAnnotation(DomainEventHandler::class.java)
        assertNotNull(customAnnotation)
        assertEquals("order", customAnnotation.namespace)
        assertEquals("OrderPlaced", customAnnotation.name)
    }

    @Test
    fun `domain event publisher annotation should default to undefined type`() {
        val withDefaults = EventPublishingFixture::class.java.getMethod("publishWithDefaults")
        val withCustomValues = EventPublishingFixture::class.java.getMethod("publishWithCustomValues")

        val defaultAnnotation = withDefaults.getAnnotation(DomainEventPublisher::class.java)
        assertNotNull(defaultAnnotation)
        assertEquals("", defaultAnnotation.publishes)
        assertEquals(DomainEventPublisher.PublisherType.UNDEFINED, defaultAnnotation.type)

        val customAnnotation = withCustomValues.getAnnotation(DomainEventPublisher::class.java)
        assertNotNull(customAnnotation)
        assertEquals("order.OrderPlaced", customAnnotation.publishes)
        assertEquals(DomainEventPublisher.PublisherType.EXTERNAL, customAnnotation.type)
    }

    @Test
    fun `externalized annotation should default value and target to empty strings`() {
        val withDefaults = DefaultedExternalEvent::class.java.getAnnotation(Externalized::class.java)
        val withCustomValues = CustomExternalEvent::class.java.getAnnotation(Externalized::class.java)

        assertNotNull(withDefaults)
        assertEquals("", withDefaults.value)
        assertEquals("", withDefaults.target)

        assertNotNull(withCustomValues)
        assertEquals("orders", withCustomValues.value)
        assertEquals("order-events", withCustomValues.target)
    }

    @Test
    fun `publisher type should expose internal external and undefined values`() {
        assertEquals(
            listOf(
                DomainEventPublisher.PublisherType.INTERNAL,
                DomainEventPublisher.PublisherType.EXTERNAL,
                DomainEventPublisher.PublisherType.UNDEFINED,
            ),
            DomainEventPublisher.PublisherType.entries.toList(),
        )
    }

    @Test
    fun `custom annotation should be transitively meta annotated with aggregate`() {
        assertNotNull(CustomAggregate::class.java.getAnnotation(Aggregate::class.java))
        assertNotNull(
            Aggregate::class.java.getAnnotation(Entity::class.java),
            "Aggregate should itself be meta annotated with @Entity",
        )
    }

    @Test
    fun `annotated fixture class should carry the expected stereotype annotations directly`() {
        val annotations = SampleAggregate::class.java.annotations.map { it.annotationClass }

        assertTrue(Aggregate::class in annotations)
        assertTrue(SampleAggregate::class.java.getAnnotation(Entity::class.java) == null)
    }

    @Test
    fun `identifiable implementation should expose their identifier via getId`() {
        val id = SampleId("sample-1")
        val aggregate = SampleAggregate(id)

        assertEquals(id, aggregate.getId())
        assertTrue(Identifiable::class.java.isAssignableFrom(SampleAggregate::class.java))
    }

    @Test
    fun `identifier implementation should be assignable to the marker interface`() {
        assertTrue(Identifier::class.java.isAssignableFrom(SampleId::class.java))
        assertTrue(SampleId::class.java.isInterface.not())
        assertTrue(Identifiable::class.java.isInterface)
        assertTrue(Identifier::class.java.isInterface)
    }
}

@DomainEvent
private class DefaultedEvent

@DomainEvent(namespace = "order", name = "OrderPlaced")
private class CustomEvent

@Externalized
private class DefaultedExternalEvent

@Externalized(value = "orders", target = "order-events")
private class CustomExternalEvent

@Aggregate
private class SampleAggregate(
    @Identity val identifier: SampleId,
) : Identifiable<SampleId> {
    override fun getId(): SampleId = identifier
}

private class SampleId(
    val value: String,
) : Identifier

private class AssociatedFixture {
    @Association
    val reference: SampleId = SampleId("reference")

    @Association(aggregateType = SampleAggregate::class)
    val customReference: SampleId = SampleId("custom-reference")
}

private class EventHandlingFixture {
    @DomainEventHandler
    fun handleWithDefaults() = Unit

    @DomainEventHandler(namespace = "order", name = "OrderPlaced")
    fun handleWithCustomValues() = Unit
}

private class EventPublishingFixture {
    @DomainEventPublisher
    fun publishWithDefaults() = Unit

    @DomainEventPublisher(
        publishes = "order.OrderPlaced",
        type = DomainEventPublisher.PublisherType.EXTERNAL,
    )
    fun publishWithCustomValues() = Unit
}

@Aggregate
@Stereotype(
    value = "custom",
    name = "custom-name",
    id = "custom-id",
    groups = ["group-a", "group-b"],
    priority = 7,
    inherited = false,
)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
annotation class CustomAggregate

@Stereotype(priority = 5)
@Target(AnnotationTarget.CLASS, AnnotationTarget.ANNOTATION_CLASS)
private annotation class DefaultStereotyped
