package org.deblock.exercise.adapters.output.http.crazyair

import org.deblock.exercise.adapters.output.http.crazyair.CrazyAirMapper.toDomain
import org.deblock.exercise.adapters.output.http.crazyair.CrazyAirMapper.toRequest
import org.deblock.exercise.domain.flight.fixtures.FlightFixtures.aFlightSearch
import org.deblock.exercise.domain.flight.valueobject.FlightTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import support.fixtures.SupplierFixtures.aCrazyAirResponse

class CrazyAirMapperTest {
    @Test
    fun `given a group search when mapping to CrazyAir then the route dates and passenger count are preserved`() {
        // Given
        val search = aFlightSearch(passengers = 4)

        // When
        val request = search.toRequest()

        // Then
        assertEquals(search.origin.value, request.origin)
        assertEquals(search.destination.value, request.destination)
        assertEquals(search.departureDate, request.departureDate)
        assertEquals(search.returnDate, request.returnDate)
        assertEquals(4, request.passengerCount)
    }

    @Test
    fun `given a CrazyAir offer when mapping a flight then the total is rounded and times remain local`() {
        // Given
        val offer = aCrazyAirResponse()

        // When
        val flight = offer.toDomain()

        // Then
        assertEquals("CrazyAir", flight.supplier)
        assertEquals(offer.airline, flight.airline)
        assertEquals("120.01".toBigDecimal(), flight.fare.value)
        assertEquals(offer.departureAirportCode, flight.departureAirport.value)
        assertEquals(offer.destinationAirportCode, flight.destinationAirport.value)
        assertEquals(FlightTime.Local(offer.departureDate), flight.departure)
        assertEquals(FlightTime.Local(offer.arrivalDate), flight.arrival)
    }

    @Test
    fun `given an invalid CrazyAir airport when mapping a flight then the offer is rejected`() {
        // Given
        val offer = aCrazyAirResponse().copy(departureAirportCode = "XX")

        // When / Then
        assertThrows<IllegalArgumentException> { offer.toDomain() }
    }
}
