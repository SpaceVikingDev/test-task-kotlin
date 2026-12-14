package org.deblock.exercise.adapters.output.http

import org.deblock.exercise.adapters.output.http.crazyair.RetrieveCrazyAirFlightsHttpAdapter
import org.deblock.exercise.application.flight.exception.RetrieveFlightsException
import org.deblock.exercise.application.flight.exception.RetrieveFlightsException.Reason
import org.deblock.exercise.domain.flight.fixtures.FlightFixtures.aFlightSearch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.http.HttpStatusCode
import org.springframework.http.MediaType
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.match.MockRestRequestMatchers.anything
import org.springframework.test.web.client.response.MockRestResponseCreators.withException
import org.springframework.test.web.client.response.MockRestResponseCreators.withStatus
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import org.springframework.web.client.RestClient
import java.net.ConnectException
import java.net.http.HttpTimeoutException

class SupplierHttpTest {
    private val builder = RestClient.builder().baseUrl("https://supplier.test/flights")
    private val server = MockRestServiceServer.bindTo(builder).build()
    private val supplier = RetrieveCrazyAirFlightsHttpAdapter(crazyAirRestClient = builder.build())

    @ParameterizedTest
    @CsvSource(
        "404, REQUEST_REJECTED",
        "408, TIMEOUT",
        "429, RATE_LIMITED",
        "503, SUPPLIER_UNAVAILABLE",
        "504, TIMEOUT"
    )
    fun `given a supplier error when searching then the failure is classified without exposing the body`(status: Int, reason: Reason) {
        // Given
        server.expect(anything()).andRespond(withStatus(HttpStatusCode.valueOf(status)).body("private supplier details"))

        // When
        val error = assertThrows<RetrieveFlightsException> { supplier.retrieve(aFlightSearch()) }

        // Then
        assertEquals("CrazyAir", error.supplier)
        assertEquals(reason, error.reason)
        assertFalse(error.message.orEmpty().contains("private supplier details"))
    }

    @Test
    fun `given a supplier timeout when searching then the failure is a timeout`() {
        // Given
        server.expect(anything()).andRespond(withException(HttpTimeoutException("timed out")))

        // When
        val error = assertThrows<RetrieveFlightsException> { supplier.retrieve(aFlightSearch()) }

        // Then
        assertEquals(Reason.TIMEOUT, error.reason)
    }

    @Test
    fun `given a refused connection when searching then the failure is a connection failure`() {
        // Given
        server.expect(anything()).andRespond(withException(ConnectException()))

        // When
        val error = assertThrows<RetrieveFlightsException> { supplier.retrieve(aFlightSearch()) }

        // Then
        assertEquals(Reason.CONNECTION_FAILURE, error.reason)
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "[null]", "not-json"])
    fun `given an unreadable offer when searching then the failure is an invalid response`(body: String) {
        // Given
        server.expect(anything()).andRespond(withSuccess(body, MediaType.APPLICATION_JSON))

        // When
        val error = assertThrows<RetrieveFlightsException> { supplier.retrieve(aFlightSearch()) }

        // Then
        assertEquals(Reason.INVALID_RESPONSE, error.reason)
    }
}
