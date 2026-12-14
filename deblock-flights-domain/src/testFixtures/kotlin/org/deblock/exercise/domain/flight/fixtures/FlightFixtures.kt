package org.deblock.exercise.domain.flight.fixtures

import org.deblock.exercise.domain.flight.valueobject.AirportCode
import org.deblock.exercise.domain.flight.valueobject.Fare
import org.deblock.exercise.domain.flight.valueobject.Flight
import org.deblock.exercise.domain.flight.valueobject.FlightSearch
import org.deblock.exercise.domain.flight.valueobject.FlightTime
import org.deblock.exercise.domain.flight.valueobject.PassengerCount
import java.time.LocalDate

object FlightFixtures {
    private val date = LocalDate.of(2030, 6, 1)
    private val origin = AirportCode.of("LHR")
    private val destination = AirportCode.of("AMS")

    fun aFlightSearch(passengers: Int = 2) = FlightSearch(
        origin = origin,
        destination = destination,
        departureDate = date,
        returnDate = date.plusDays(2),
        numberOfPassengers = PassengerCount.of(passengers)
    )

    fun aFlight(supplier: String = "CrazyAir", price: String = "120.00") = Flight(
        airline = "North Air",
        supplier = supplier,
        fare = Fare.of(price.toBigDecimal()),
        departureAirport = origin,
        destinationAirport = destination,
        departure = FlightTime.Local(date.atTime(8, 30)),
        arrival = FlightTime.Local(date.atTime(10, 45))
    )
}
