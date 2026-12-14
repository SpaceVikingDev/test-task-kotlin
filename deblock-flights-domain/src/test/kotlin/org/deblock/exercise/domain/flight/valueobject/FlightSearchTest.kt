package org.deblock.exercise.domain.flight.valueobject

import org.deblock.exercise.domain.flight.fixtures.FlightFixtures.aFlightSearch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class FlightSearchTest {
    @ParameterizedTest
    @ValueSource(strings = ["", "LH", "LHRR", "lhr", "L1R", "ÄMS", " LHR"])
    fun `given an invalid airport code when parsing it then it is rejected`(code: String) {
        // Given / When / Then
        assertThrows<IllegalArgumentException> { AirportCode.of(code) }
    }

    @Test
    fun `given matching airports when creating a search then it is rejected`() {
        // Given
        val search = aFlightSearch()

        // When / Then
        assertThrows<IllegalArgumentException> { search.copy(destination = search.origin) }
    }

    @Test
    fun `given a return before departure when creating a search then it is rejected`() {
        // Given
        val search = aFlightSearch()

        // When / Then
        assertThrows<IllegalArgumentException> { search.copy(returnDate = search.departureDate.minusDays(1)) }
    }

    @Test
    fun `given a same-day return when creating a search then it is allowed`() {
        // Given
        val search = aFlightSearch()

        // When
        val sameDay = search.copy(returnDate = search.departureDate)

        // Then
        assertEquals(sameDay.departureDate, sameDay.returnDate)
    }
}
