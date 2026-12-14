package org.deblock.exercise.adapters.input.http.flight

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.okJson
import com.github.tomakehurst.wiremock.client.WireMock.post
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.client.getForEntity
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import support.BaseIntegrationTest

class SearchFlightsEndpointIntegrationTest(
    private val client: TestRestTemplate,
    private val mapper: ObjectMapper
) : BaseIntegrationTest() {
    @Test
    fun `given one timeout when the other supplier finds no flights then the result is empty`() {
        // Given
        suppliers.stubFor(post("/crazy-air").willReturn(okJson(fixture("crazy-air")).withFixedDelay(3_500)))
        stubFlights(name = "tough-jet", body = "[]")

        // When
        val response = client.getForEntity<String>(search)

        // Then
        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals("[]", response.body)
    }

    @ParameterizedTest
    @ValueSource(strings = ["[{}]", "[null]", "not-json"])
    fun `given a malformed supplier response when searching then the valid flights are returned`(invalidBody: String) {
        // Given
        stubFlights("crazy-air")
        stubFlights(name = "tough-jet", body = invalidBody)

        // When
        val response = client.getForEntity<String>(search)

        // Then
        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals(listOf(mapper.readTree(fixture("flights"))[1]), mapper.readTree(response.body).toList())
        val generatedId = requireNotNull(response.headers.getFirst("X-Request-Id"))
        assertTrue(generatedId.isNotBlank())
        assertEquals(setOf(generatedId), suppliers.allServeEvents.map { it.request.getHeader("X-Request-Id") }.toSet())
    }

    @ParameterizedTest
    @ValueSource(ints = [404, 500])
    fun `given all suppliers fail when searching then a gateway error hides private details`(status: Int) {
        // Given
        suppliers.stubFor(post("/crazy-air").willReturn(aResponse().withStatus(status).withBody("private details")))
        suppliers.stubFor(post("/tough-jet").willReturn(aResponse().withStatus(503)))

        // When
        val response = client.getForEntity<String>(search)

        // Then
        assertEquals(HttpStatus.BAD_GATEWAY, response.statusCode)
        assertEquals(MediaType.APPLICATION_PROBLEM_JSON, response.headers.contentType)
        val body = requireNotNull(response.body)
        assertEquals("All flight suppliers are unavailable", mapper.readTree(body)["detail"].asText())
        assertFalse(body.contains("private details"))
    }

    @ParameterizedTest
    @CsvSource(
        "origin=LHR&, ''",
        "origin=LHR, origin=LH",
        "destination=AMS, destination=LHR",
        "2030-06-01, 2030-02-30",
        "2030-06-05, 2030-05-01",
        "numberOfPassengers=2, numberOfPassengers=",
        "numberOfPassengers=2, numberOfPassengers=0",
        "numberOfPassengers=2, numberOfPassengers=5",
        "numberOfPassengers=2, numberOfPassengers=two"
    )
    fun `given invalid input when searching then no supplier is contacted`(original: String, replacement: String) {
        // Given
        val invalidSearch = search.replace(original, replacement)

        // When
        val response = client.getForEntity<String>(invalidSearch)

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
        assertEquals(MediaType.APPLICATION_PROBLEM_JSON, response.headers.contentType)
        assertEquals(400, mapper.readTree(response.body)["status"].asInt())
        assertTrue(suppliers.allServeEvents.isEmpty())
    }
}
