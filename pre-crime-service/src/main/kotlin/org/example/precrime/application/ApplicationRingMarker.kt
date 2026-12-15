package org.example.precrime.application

import org.example.precrime.stereotype.ApplicationRing

/**
 * Marks the `org.example.precrime.application` package (and its sub-packages) as the application ring of the
 * onion architecture. Kotlin cannot annotate packages, so the [ApplicationRing] annotation is carried by this
 * marker type instead of a Java `package-info.java`.
 */
@ApplicationRing
internal object ApplicationRingMarker
