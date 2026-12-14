package org.deblock.exercise.adapters.output.http.toughjet

import org.deblock.exercise.adapters.output.http.toughjet.ToughJetMapper.SUPPLIER
import org.deblock.exercise.adapters.output.http.toughjet.ToughJetMapper.toDomain
import org.deblock.exercise.adapters.output.http.toughjet.ToughJetMapper.toRequest
import org.deblock.exercise.adapters.output.http.SupplierHttp.fetchFlights
import org.deblock.exercise.application.flight.ports.output.RetrieveFlightsPort
import org.deblock.exercise.domain.flight.valueobject.Flight
import org.deblock.exercise.domain.flight.valueobject.FlightSearch
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class RetrieveToughJetFlightsHttpAdapter(private val toughJetRestClient: RestClient) : RetrieveFlightsPort {
    override fun retrieve(search: FlightSearch): List<Flight> =
        toughJetRestClient.fetchFlights<ToughJetResponse>(supplier = SUPPLIER, request = search.toRequest()) { it.toDomain() }
}
