package org.deblock.exercise.application.flight.ports.output

import org.deblock.exercise.application.flight.exception.RetrieveFlightsException
import org.deblock.exercise.domain.flight.valueobject.Flight
import org.deblock.exercise.domain.flight.valueobject.FlightSearch

fun interface RetrieveFlightsPort {
    /**
     * An empty list means the supplier completed the search without matches.
     * @throws RetrieveFlightsException if the supplier cannot provide a valid response.
     */
    fun retrieve(search: FlightSearch): List<Flight>
}
