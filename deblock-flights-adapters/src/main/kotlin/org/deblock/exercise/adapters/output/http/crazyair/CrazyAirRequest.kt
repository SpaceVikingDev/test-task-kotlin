package org.deblock.exercise.adapters.output.http.crazyair

import java.time.LocalDate

internal data class CrazyAirRequest(
    val origin: String,
    val destination: String,
    val departureDate: LocalDate,
    val returnDate: LocalDate,
    val passengerCount: Int
)
