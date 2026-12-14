package org.example.precrime.stereotype

/**
 * An identifiable type, i.e. anything that exposes an [Identifier].
 *
 * @param ID the type of the identifier
 */
@Stereotype(priority = 20)
interface Identifiable<ID> {
    /** Returns the identifier. */
    fun getId(): ID
}
