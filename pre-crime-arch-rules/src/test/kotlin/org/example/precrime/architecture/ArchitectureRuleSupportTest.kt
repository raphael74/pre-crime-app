package org.example.precrime.architecture

import com.tngtech.archunit.core.domain.JavaClass
import com.tngtech.archunit.core.importer.ClassFileImporter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ArchitectureRuleSupportTest {
    @Test
    fun `described predicate should retain its description`() {
        val predicate = describedPredicate<String>("are longer than three") { it.length > 3 }

        assertEquals("are longer than three", predicate.description)
    }

    @Test
    fun `described predicate should delegate to the test lambda`() {
        val predicate = describedPredicate<String>("are longer than three") { it.length > 3 }

        assertTrue(predicate.test("abcd"))
        assertFalse(predicate.test("ab"))
        assertFalse(predicate.test(""))
    }

    @Test
    fun `described predicate should work with java class predicates`() {
        val predicate =
            describedPredicate<JavaClass>("are in the valid fixtures") {
                it.packageName == VALID_PACKAGE
            }
        val classes = ClassFileImporter().importPackages(VALID_PACKAGE)

        assertTrue(classes.all { predicate.test(it) })
    }

    @Test
    fun `abbreviated name should reduce every package fragment to its first character`() {
        val validAggregate = importClass(VALID_PACKAGE, "ValidAggregate")

        assertEquals("o.e.p.a.t.v.ValidAggregate", validAggregate.abbreviatedName())
    }

    @Test
    fun `abbreviated name should work for nested package fixtures`() {
        val domainModel =
            importClass(
                "org.example.precrime.architecture.testfixtures.onionvalid.domain",
                "DomainModel",
            )

        assertEquals("o.e.p.a.t.o.d.DomainModel", domainModel.abbreviatedName())
    }

    @Test
    fun `abbreviated name should work for jdk classes`() {
        val stringClass = importClass("java.lang", "String")

        assertEquals("j.l.String", stringClass.abbreviatedName())
    }

    private fun importClass(
        packageName: String,
        simpleName: String,
    ): JavaClass {
        val classes = ClassFileImporter().importPackages(packageName)
        return classes.firstOrNull { it.simpleName == simpleName }
            ?: throw IllegalArgumentException("Class $simpleName not found in package $packageName: $classes")
    }

    private companion object {
        const val VALID_PACKAGE = "org.example.precrime.architecture.testfixtures.valid"
    }
}
