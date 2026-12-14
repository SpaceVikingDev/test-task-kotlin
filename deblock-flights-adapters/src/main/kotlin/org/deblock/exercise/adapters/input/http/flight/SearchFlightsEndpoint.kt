package org.deblock.exercise.adapters.input.http.flight

import org.deblock.exercise.adapters.input.http.flight.SearchFlightsMapper.toCommand
import org.deblock.exercise.adapters.input.http.flight.SearchFlightsMapper.toResponse
import org.deblock.exercise.application.flight.ports.input.SearchFlightsPort
import org.deblock.exercise.openapi.SearchFlightsApi
import org.deblock.exercise.openapi.models.SearchFlightsResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
class SearchFlightsEndpoint(private val searchFlightsPort: SearchFlightsPort) : SearchFlightsApi {
    override fun searchFlights(
        origin: String,
        destination: String,
        departureDate: LocalDate,
        returnDate: LocalDate,
        numberOfPassengers: Int
    ): ResponseEntity<List<SearchFlightsResponse>> {
        val command = toCommand(
            origin = origin,
            destination = destination,
            departureDate = departureDate,
            returnDate = returnDate,
            numberOfPassengers = numberOfPassengers
        )
        val result = searchFlightsPort execute command
        return ResponseEntity.ok(result.toResponse())
    }
}
