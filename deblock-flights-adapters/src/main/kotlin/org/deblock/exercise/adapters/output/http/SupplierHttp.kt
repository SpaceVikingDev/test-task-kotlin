package org.deblock.exercise.adapters.output.http

import org.deblock.exercise.application.flight.exception.RetrieveFlightsException
import org.deblock.exercise.application.flight.exception.RetrieveFlightsException.Reason
import org.deblock.exercise.domain.flight.valueobject.Flight
import org.slf4j.LoggerFactory
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestClientResponseException
import org.springframework.web.client.toEntity
import java.net.SocketTimeoutException
import java.net.http.HttpTimeoutException

internal object SupplierHttp {
    private val logger = LoggerFactory.getLogger(javaClass)

    inline fun <reified T : Any> RestClient.fetchFlights(
        supplier: String,
        request: Any,
        toDomain: (T) -> Flight
    ): List<Flight> {
        logger.info("Searching supplier {}", supplier)
        val response = try {
            post().body(request).retrieve().toEntity<Array<T?>>()
        } catch (error: RestClientException) {
            throw failure(supplier = supplier, cause = error)
        }

        val flights = try {
            require(response.statusCode.is2xxSuccessful) { "Unexpected supplier status" }
            requireNotNull(response.body) { "Missing supplier response" }
                .map { toDomain(requireNotNull(it) { "Missing flight" }) }
        } catch (error: IllegalArgumentException) {
            throw failure(supplier = supplier, cause = error)
        } catch (error: ArithmeticException) {
            throw failure(supplier = supplier, cause = error)
        }
        logger.info("Supplier {} completed search (flights={})", supplier, flights.size)
        return flights
    }

    private fun failure(supplier: String, cause: Exception): RetrieveFlightsException {
        val status = (cause as? RestClientResponseException)?.statusCode?.value()
        val reason = when {
            cause is ResourceAccessException -> {
                val timedOut = cause.contains(HttpTimeoutException::class.java) || cause.contains(SocketTimeoutException::class.java)
                if (timedOut) Reason.TIMEOUT else Reason.CONNECTION_FAILURE
            }
            status == 408 || status == 504 -> Reason.TIMEOUT
            status == 429 -> Reason.RATE_LIMITED
            status in 400..499 -> Reason.REQUEST_REJECTED
            status in 500..599 -> Reason.SUPPLIER_UNAVAILABLE
            else -> Reason.INVALID_RESPONSE
        }
        // Supplier exception messages can contain response bodies and credentials.
        logger.error("Supplier {} failed (reason={}, status={})", supplier, reason, status ?: "none")
        return RetrieveFlightsException(supplier = supplier, reason = reason, cause = cause)
    }
}
