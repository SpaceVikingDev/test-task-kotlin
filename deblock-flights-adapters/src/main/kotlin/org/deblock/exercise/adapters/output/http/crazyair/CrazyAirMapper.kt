package org.deblock.exercise.adapters.output.http.crazyair

import org.deblock.exercise.domain.flight.valueobject.AirportCode
import org.deblock.exercise.domain.flight.valueobject.Fare
import org.deblock.exercise.domain.flight.valueobject.Flight
import org.deblock.exercise.domain.flight.valueobject.FlightSearch
import org.deblock.exercise.domain.flight.valueobject.FlightTime

internal object CrazyAirMapper {
    const val SUPPLIER = "CrazyAir"

    fun FlightSearch.toRequest() = CrazyAirRequest(
        origin = origin.value,
        destination = destination.value,
        departureDate = departureDate,
        returnDate = returnDate,
        passengerCount = numberOfPassengers.value
    )

    fun CrazyAirResponse.toDomain() = Flight(
        airline = airline,
        supplier = SUPPLIER,
        fare = Fare.of(price),
        departureAirport = AirportCode.of(departureAirportCode),
        destinationAirport = AirportCode.of(destinationAirportCode),
        departure = FlightTime.Local(departureDate),
        arrival = FlightTime.Local(arrivalDate)
    )
}
