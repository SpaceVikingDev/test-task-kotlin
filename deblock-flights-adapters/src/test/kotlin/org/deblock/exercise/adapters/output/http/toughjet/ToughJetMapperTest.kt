package org.deblock.exercise.adapters.output.http.toughjet

import org.deblock.exercise.adapters.output.http.toughjet.ToughJetMapper.toDomain
import org.deblock.exercise.adapters.output.http.toughjet.ToughJetMapper.toRequest
import org.deblock.exercise.domain.flight.fixtures.FlightFixtures.aFlightSearch
import org.deblock.exercise.domain.flight.valueobject.FlightTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import support.fixtures.SupplierFixtures.aToughJetResponse

class ToughJetMapperTest {
    @Test
    fun `given a group search when mapping to ToughJet then every passenger is counted as an adult`() {
        // Given
        val search = aFlightSearch(passengers = 3)

        // When
        val request = search.toRequest()

        // Then
        assertEquals(search.origin.value, request.from)
        assertEquals(search.destination.value, request.to)
        assertEquals(search.departureDate, request.outboundDate)
        assertEquals(search.returnDate, request.inboundDate)
        assertEquals(3, request.numberOfAdults)
    }

    @Test
    fun `given a ToughJet offer when mapping a flight then discount and tax are applied and instants are preserved`() {
        // Given
        val offer = aToughJetResponse()

        // When
        val flight = offer.toDomain()

        // Then
        assertEquals("ToughJet", flight.supplier)
        assertEquals(offer.carrier, flight.airline)
        assertEquals("95.96".toBigDecimal(), flight.fare.value)
        assertEquals(offer.departureAirportName, flight.departureAirport.value)
        assertEquals(offer.arrivalAirportName, flight.destinationAirport.value)
        assertEquals(FlightTime.Utc(offer.outboundDateTime), flight.departure)
        assertEquals(FlightTime.Utc(offer.inboundDateTime), flight.arrival)
    }

    @Test
    fun `given an excessive ToughJet discount when mapping a flight then the offer is rejected`() {
        // Given
        val offer = aToughJetResponse().copy(discount = "101".toBigDecimal())

        // When / Then
        assertThrows<IllegalArgumentException> { offer.toDomain() }
    }
}
