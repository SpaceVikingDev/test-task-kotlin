package org.deblock.exercise.adapters.output.http.toughjet

import org.deblock.exercise.domain.flight.valueobject.AirportCode
import org.deblock.exercise.domain.flight.valueobject.Fare
import org.deblock.exercise.domain.flight.valueobject.Flight
import org.deblock.exercise.domain.flight.valueobject.FlightSearch
import org.deblock.exercise.domain.flight.valueobject.FlightTime

internal object ToughJetMapper {
    const val SUPPLIER = "ToughJet"

    fun FlightSearch.toRequest() = ToughJetRequest(
        from = origin.value,
        to = destination.value,
        outboundDate = departureDate,
        inboundDate = returnDate,
        numberOfAdults = numberOfPassengers.value
    )

    fun ToughJetResponse.toDomain() = Flight(
        airline = carrier,
        supplier = SUPPLIER,
        fare = Fare.fromBreakdown(basePrice = basePrice, tax = tax, discountPercent = discount),
        departureAirport = AirportCode.of(departureAirportName),
        destinationAirport = AirportCode.of(arrivalAirportName),
        departure = FlightTime.Utc(outboundDateTime),
        arrival = FlightTime.Utc(inboundDateTime)
    )
}
