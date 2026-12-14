package org.deblock.exercise.adapters.shared

import org.slf4j.MDC

internal object RequestId {
    const val HEADER = "X-Request-Id"
    private const val KEY = "requestId"

    val current: String?
        get() = MDC.get(KEY)

    fun withId(id: String, action: () -> Unit) = MDC.putCloseable(KEY, id).use { action() }
}
