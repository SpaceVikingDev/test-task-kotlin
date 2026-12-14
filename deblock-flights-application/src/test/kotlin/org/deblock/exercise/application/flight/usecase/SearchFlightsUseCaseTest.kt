package org.deblock.exercise.application.flight.usecase

import org.deblock.exercise.application.flight.exception.NoSuppliersAvailableException
import org.deblock.exercise.application.flight.exception.RetrieveFlightsException
import org.deblock.exercise.application.flight.ports.input.SearchFlightsPort.Command
import org.deblock.exercise.application.flight.ports.output.RetrieveFlightsPort
import org.deblock.exercise.domain.flight.fixtures.FlightFixtures.aFlight
import org.deblock.exercise.domain.flight.fixtures.FlightFixtures.aFlightSearch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.io.IOException
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class SearchFlightsUseCaseTest {
    private val command = Command(search = aFlightSearch())
    private val unavailable = RetrieveFlightsPort {
        throw RetrieveFlightsException(
            supplier = "Offline",
            reason = RetrieveFlightsException.Reason.CONNECTION_FAILURE,
            cause = IOException()
        )
    }

    @Test
    fun `given three suppliers when searching then all flights are sorted and equal fares are retained`() {
        // Given
        val cheapest = aFlight(supplier = "A", price = "10.00")
        val tied = aFlight(supplier = "B", price = "10.004")
        val middle = aFlight(supplier = "C", price = "10.005")
        val highest = aFlight(supplier = "A", price = "100.00")
        val useCase = useCaseWith(
            RetrieveFlightsPort { listOf(highest, cheapest) },
            RetrieveFlightsPort { listOf(tied) },
            RetrieveFlightsPort { listOf(middle) }
        )

        // When
        val result = useCase execute command

        // Then
        assertEquals(listOf(cheapest, tied, middle, highest), result.flights)
    }

    @Test
    fun `given one supplier fails when another finds flights then those flights are returned`() {
        // Given
        val flight = aFlight()
        val useCase = useCaseWith(unavailable, RetrieveFlightsPort { listOf(flight) })

        // When
        val result = useCase execute command

        // Then
        assertEquals(listOf(flight), result.flights)
    }

    @Test
    fun `given one supplier fails when another has no matches then the search is empty`() {
        // Given
        val useCase = useCaseWith(unavailable, RetrieveFlightsPort { emptyList() })

        // When
        val result = useCase execute command

        // Then
        assertTrue(result.flights.isEmpty())
    }

    @Test
    fun `given all suppliers fail when searching then the outage is reported`() {
        // Given
        val useCase = useCaseWith(unavailable, unavailable)

        // When / Then
        assertThrows<NoSuppliersAvailableException> { useCase execute command }
    }

    @Test
    fun `given two suppliers when searching then both start before either completes`() {
        // Given
        val rendezvous = CyclicBarrier(2)
        val supplier = RetrieveFlightsPort {
            rendezvous.await(5, TimeUnit.SECONDS)
            emptyList()
        }

        Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            val useCase = SearchFlightsUseCase(suppliers = listOf(supplier, supplier), executor = executor)

            // When
            val result = useCase execute command

            // Then
            assertTrue(result.flights.isEmpty())
        }
    }

    private fun useCaseWith(vararg suppliers: RetrieveFlightsPort) =
        SearchFlightsUseCase(suppliers = suppliers.toList(), executor = { task -> task.run() })
}
