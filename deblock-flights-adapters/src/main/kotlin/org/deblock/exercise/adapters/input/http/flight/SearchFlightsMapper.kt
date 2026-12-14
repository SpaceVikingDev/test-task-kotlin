package org.deblock.exercise.adapters.input.http.flight

import org.deblock.exercise.application.flight.ports.input.SearchFlightsPort
import org.deblock.exercise.domain.flight.valueobject.AirportCode
import org.deblock.exercise.domain.flight.valueobject.FlightSearch
import org.deblock.exercise.domain.flight.valueobject.FlightTime
import org.deblock.exercise.domain.flight.valueobject.PassengerCount
import org.deblock.exercise.openapi.models.SearchFlightsResponse
import java.time.LocalDate
import java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME

internal object SearchFlightsMapper {
    fun toCommand(
        origin: String,
        destination: String,
        departureDate: LocalDate,
        returnDate: LocalDate,
        numberOfPassengers: Int
    ) = SearchFlightsPort.Command(
        search = FlightSearch(
            origin = AirportCode.of(origin),
            destination = AirportCode.of(destination),
            departureDate = departureDate,
            returnDate = returnDate,
            numberOfPassengers = PassengerCount.of(numberOfPassengers)
        )
    )

    fun SearchFlightsPort.Result.toResponse() = flights.map { flight ->
        SearchFlightsResponse(
            airline = flight.airline,
            supplier = flight.supplier,
            fare = flight.fare.value,
            departureAirportCode = flight.departureAirport.value,
            destinationAirportCode = flight.destinationAirport.value,
            departureDate = flight.departure.isoDateTime(),
            arrivalDate = flight.arrival.isoDateTime()
        )
    }

    private fun FlightTime.isoDateTime(): String = when (this) {
        is FlightTime.Local -> time.format(ISO_LOCAL_DATE_TIME)
        is FlightTime.Utc -> time.toString()
    }
}
