package org.deblock.exercise.domain.flight.valueobject

data class Flight(
    val airline: String,
    val supplier: String,
    val fare: Fare,
    val departureAirport: AirportCode,
    val destinationAirport: AirportCode,
    val departure: FlightTime,
    val arrival: FlightTime
) {
    init {
        require(airline.isNotBlank()) { "Airline must not be blank" }
        require(supplier.isNotBlank()) { "Supplier must not be blank" }
    }
}
