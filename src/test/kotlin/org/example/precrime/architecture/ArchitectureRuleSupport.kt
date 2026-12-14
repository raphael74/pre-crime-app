package org.example.precrime.architecture

import com.tngtech.archunit.base.DescribedPredicate
import com.tngtech.archunit.core.domain.JavaClass

/** Creates a [DescribedPredicate] from a description and a test lambda. */
internal fun <T> describedPredicate(
    description: String,
    test: (T) -> Boolean,
): DescribedPredicate<T> =
    object : DescribedPredicate<T>(description) {
        override fun test(input: T): Boolean = test(input)
    }

/** The abbreviated (every package fragment reduced to its first character) name of this class, e.g. `o.e.p.d.Vision`. */
internal fun JavaClass.abbreviatedName(): String {
    val abbreviatedPackage =
        packageName
            .split('.')
            .filter { it.isNotEmpty() }
            .joinToString(".") { it.first().toString() }
    return if (abbreviatedPackage.isEmpty()) simpleName else "$abbreviatedPackage.$simpleName"
}
