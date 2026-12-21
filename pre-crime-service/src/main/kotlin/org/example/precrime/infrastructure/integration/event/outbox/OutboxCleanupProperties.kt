package org.example.precrime.infrastructure.integration.event.outbox

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "precrime.outbox.cleanup")
class OutboxCleanupProperties {
    var retentionDays: Long = 7
}
