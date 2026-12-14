package org.deblock.exercise.application.flight.usecase

import org.deblock.exercise.application.flight.exception.NoSuppliersAvailableException
import org.deblock.exercise.application.flight.exception.RetrieveFlightsException
import org.deblock.exercise.application.flight.ports.input.SearchFlightsPort
import org.deblock.exercise.application.flight.ports.input.SearchFlightsPort.Command
import org.deblock.exercise.application.flight.ports.input.SearchFlightsPort.Result
import org.deblock.exercise.application.flight.ports.output.RetrieveFlightsPort
import org.deblock.exercise.domain.flight.valueobject.Flight
import org.deblock.exercise.domain.flight.valueobject.FlightSearch
import java.lang.System.Logger.Level.INFO
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor

class SearchFlightsUseCase(
    private val suppliers: List<RetrieveFlightsPort>,
    private val executor: Executor
) : SearchFlightsPort {
    private val logger = System.getLogger(javaClass.name)

    override fun execute(command: Command): Result {
        logger.log(INFO, "Searching ${suppliers.size} suppliers")
        val searches = suppliers.map { supplier ->
            CompletableFuture.supplyAsync({ retrieve(supplier = supplier, search = command.search) }, executor)
        }
        val successful = searches.mapNotNull { it.join() }
        if (successful.isEmpty()) throw NoSuppliersAvailableException()

        val flights = successful.stream()
            .flatMap { it.stream() }
            .sorted(compareBy(Flight::fare))
            .toList()
        logger.log(INFO, "Found ${flights.size} flights from ${successful.size} of ${suppliers.size} suppliers")
        return Result(flights)
    }

    private fun retrieve(supplier: RetrieveFlightsPort, search: FlightSearch): List<Flight>? =
        try {
            supplier.retrieve(search)
        } catch (_: RetrieveFlightsException) {
            null
        }
}
