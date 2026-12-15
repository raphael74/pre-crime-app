package org.example.precrime.architecture

import com.tngtech.archunit.base.DescribedPredicate
import com.tngtech.archunit.core.domain.JavaClass
import com.tngtech.archunit.core.domain.JavaPackage
import org.example.precrime.stereotype.ApplicationRing
import org.example.precrime.stereotype.DomainRing
import org.example.precrime.stereotype.InfrastructureRing

/** Creates a [DescribedPredicate] from a description and a test lambda. */
fun <T> describedPredicate(
    description: String,
    test: (T) -> Boolean,
): DescribedPredicate<T> =
    object : DescribedPredicate<T>(description) {
        override fun test(input: T): Boolean = test(input)
    }

/** Fully-qualified names of the onion ring annotations, in innermost-to-outermost order. */
internal val onionRingNames =
    listOf(
        DomainRing::class.java.name,
        ApplicationRing::class.java.name,
        InfrastructureRing::class.java.name,
    )

/**
 * The onion ring this type belongs to, as the fully-qualified name of the ring annotation, or `null` when no ring
 * applies. A type belongs to the ring of its closest ring annotation: a (meta-)annotation on the type itself takes
 * precedence over a marker in its package, and a marker in a parent package applies to sub-packages only until a
 * closer package declares its own marker.
 */
internal fun JavaClass.ringName(): String? {
    onionRingNames.firstOrNull { isMetaAnnotatedWith(it) }?.let { return it }

    var pkg: JavaPackage? = getPackage()
    while (pkg != null) {
        onionRingNames.firstOrNull { pkg.isMetaAnnotatedWith(it) || pkg.containsTypeAnnotatedWith(it) }?.let { return it }
        pkg = pkg.parent.orElse(null)
    }
    return null
}

private fun JavaPackage.containsTypeAnnotatedWith(annotationName: String): Boolean = classes.any { it.isMetaAnnotatedWith(annotationName) }

/** The abbreviated (every package fragment reduced to its first character) name of this class, e.g. `o.e.p.d.Vision`. */
fun JavaClass.abbreviatedName(): String {
    val abbreviatedPackage =
        packageName
            .split('.')
            .filter { it.isNotEmpty() }
            .joinToString(".") { it.first().toString() }
    return if (abbreviatedPackage.isEmpty()) simpleName else "$abbreviatedPackage.$simpleName"
}
