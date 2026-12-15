package org.example.precrime.domain

import org.example.precrime.stereotype.DomainRing

/**
 * Marks the `org.example.precrime.domain` package (and its sub-packages) as the domain ring of the onion
 * architecture. Kotlin cannot annotate packages, so the [DomainRing] annotation is carried by this marker type
 * instead of a Java `package-info.java`.
 */
@DomainRing
internal object DomainRingMarker
