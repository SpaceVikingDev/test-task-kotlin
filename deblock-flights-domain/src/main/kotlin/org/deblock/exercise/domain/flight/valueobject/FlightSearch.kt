package org.deblock.exercise.domain.flight.valueobject

import java.time.LocalDate

data class FlightSearch(
    val origin: AirportCode,
    val destination: AirportCode,
    val departureDate: LocalDate,
    val returnDate: LocalDate,
    val numberOfPassengers: PassengerCount
) {
    init {
        require(origin != destination) { "Origin and destination must differ" }
        require(returnDate >= departureDate) { "Return date cannot precede departure date" }
    }
}
