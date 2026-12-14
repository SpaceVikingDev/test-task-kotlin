package org.deblock.exercise.application.flight.exception

class RetrieveFlightsException(
    val supplier: String,
    val reason: Reason,
    cause: Exception
) : RuntimeException("Failed to retrieve flights from $supplier ($reason)", cause) {
    enum class Reason {
        TIMEOUT,
        CONNECTION_FAILURE,
        REQUEST_REJECTED,
        RATE_LIMITED,
        SUPPLIER_UNAVAILABLE,
        INVALID_RESPONSE
    }
}
