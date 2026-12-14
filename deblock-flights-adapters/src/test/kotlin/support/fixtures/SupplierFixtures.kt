package support.fixtures

import org.deblock.exercise.adapters.output.http.crazyair.CrazyAirResponse
import org.deblock.exercise.adapters.output.http.toughjet.ToughJetResponse
import java.time.Instant
import java.time.LocalDateTime

internal object SupplierFixtures {
    fun aCrazyAirResponse() = CrazyAirResponse(
        airline = "North Air",
        price = "120.005".toBigDecimal(),
        departureAirportCode = "LHR",
        destinationAirportCode = "AMS",
        departureDate = LocalDateTime.parse("2030-06-01T10:00:00"),
        arrivalDate = LocalDateTime.parse("2030-06-01T12:15:00")
    )

    fun aToughJetResponse() = ToughJetResponse(
        carrier = "Cloud",
        basePrice = "100.004".toBigDecimal(),
        tax = "8.454".toBigDecimal(),
        discount = "12.5".toBigDecimal(),
        departureAirportName = "AMS",
        arrivalAirportName = "LHR",
        outboundDateTime = Instant.parse("2030-06-01T14:00:00Z"),
        inboundDateTime = Instant.parse("2030-06-01T15:10:00Z")
    )
}
