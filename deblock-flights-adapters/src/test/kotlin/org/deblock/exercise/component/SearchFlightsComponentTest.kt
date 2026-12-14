package org.deblock.exercise.component

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.tomakehurst.wiremock.client.WireMock.equalTo
import com.github.tomakehurst.wiremock.client.WireMock.equalToJson
import com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor
import com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import support.BaseIntegrationTest

class SearchFlightsComponentTest(
    private val client: TestRestTemplate,
    private val mapper: ObjectMapper
) : BaseIntegrationTest() {
    @Test
    fun `given two suppliers when searching flights then both are queried and fares are ordered`() {
        // Given
        stubFlights("crazy-air")
        stubFlights("tough-jet")
        val headers = HttpHeaders().apply { set("X-Request-Id", "flight-search-42") }

        // When
        val response = client.exchange(search, HttpMethod.GET, HttpEntity<Void>(headers), String::class.java)

        // Then
        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals("flight-search-42", response.headers.getFirst("X-Request-Id"))
        val body = requireNotNull(response.body)
        assertEquals(mapper.readTree(fixture("flights")), mapper.readTree(body))
        assertTrue(body.contains("\"fare\":145.00"))
        verifySearch(
            path = "/crazy-air",
            json = """{"origin":"LHR","destination":"AMS","departureDate":"2030-06-01","returnDate":"2030-06-05","passengerCount":2}"""
        )
        verifySearch(
            path = "/tough-jet",
            json = """{"from":"LHR","to":"AMS","outboundDate":"2030-06-01","inboundDate":"2030-06-05","numberOfAdults":2}"""
        )
    }

    private fun verifySearch(path: String, json: String) {
        suppliers.verify(
            1,
            postRequestedFor(urlEqualTo(path))
                .withHeader("X-Request-Id", equalTo("flight-search-42"))
                .withRequestBody(equalToJson(json))
        )
    }
}
