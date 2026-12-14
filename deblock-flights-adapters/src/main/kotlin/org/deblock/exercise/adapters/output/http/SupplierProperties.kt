package org.deblock.exercise.adapters.output.http

import org.springframework.boot.context.properties.ConfigurationProperties
import java.net.URI
import java.time.Duration

@ConfigurationProperties("suppliers")
data class SupplierProperties(
    val crazyAir: Endpoint,
    val toughJet: Endpoint
) {
    data class Endpoint(val url: URI, val connectTimeout: Duration, val readTimeout: Duration) {
        init {
            require(url.scheme in setOf("http", "https") && url.host != null) { "Expected an HTTP supplier URL" }
            require(connectTimeout.toMillis() > 0 && readTimeout.toMillis() > 0) { "Timeouts must be at least one millisecond" }
        }
    }
}
