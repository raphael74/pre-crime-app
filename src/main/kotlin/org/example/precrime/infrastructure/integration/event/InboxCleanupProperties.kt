package org.example.precrime.infrastructure.integration.event

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "precrime.inbox.cleanup")
class InboxCleanupProperties {
    var retentionDays: Long = 7
}
