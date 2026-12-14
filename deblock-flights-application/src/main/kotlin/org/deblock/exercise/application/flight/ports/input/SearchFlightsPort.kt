package org.deblock.exercise.application.flight.ports.input

import org.deblock.exercise.domain.flight.valueobject.Flight
import org.deblock.exercise.domain.flight.valueobject.FlightSearch

fun interface SearchFlightsPort {
    infix fun execute(command: Command): Result

    data class Command(val search: FlightSearch)
    data class Result(val flights: List<Flight>)
}
