package org.deblock.exercise.adapters.output.http.crazyair

import org.deblock.exercise.adapters.output.http.SupplierHttp.fetchFlights
import org.deblock.exercise.adapters.output.http.crazyair.CrazyAirMapper.SUPPLIER
import org.deblock.exercise.adapters.output.http.crazyair.CrazyAirMapper.toDomain
import org.deblock.exercise.adapters.output.http.crazyair.CrazyAirMapper.toRequest
import org.deblock.exercise.application.flight.ports.output.RetrieveFlightsPort
import org.deblock.exercise.domain.flight.valueobject.Flight
import org.deblock.exercise.domain.flight.valueobject.FlightSearch
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class RetrieveCrazyAirFlightsHttpAdapter(private val crazyAirRestClient: RestClient) : RetrieveFlightsPort {
    override fun retrieve(search: FlightSearch): List<Flight> =
        crazyAirRestClient.fetchFlights<CrazyAirResponse>(supplier = SUPPLIER, request = search.toRequest()) { it.toDomain() }
}
