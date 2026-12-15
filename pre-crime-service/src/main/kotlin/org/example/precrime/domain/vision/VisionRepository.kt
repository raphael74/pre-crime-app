package org.example.precrime.domain.vision

import org.example.precrime.stereotype.Repository

@Repository
interface VisionRepository {
    fun findById(id: VisionId): Vision?

    fun create(vision: Vision)

    fun update(vision: Vision)
}
