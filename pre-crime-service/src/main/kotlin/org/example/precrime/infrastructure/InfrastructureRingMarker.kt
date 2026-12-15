package org.example.precrime.infrastructure

import org.example.precrime.stereotype.InfrastructureRing

/**
 * Marks the `org.example.precrime.infrastructure` package (and its sub-packages) as the infrastructure ring of the
 * onion architecture. Kotlin cannot annotate packages, so the [InfrastructureRing] annotation is carried by this
 * marker type instead of a Java `package-info.java`.
 */
@InfrastructureRing
internal object InfrastructureRingMarker
