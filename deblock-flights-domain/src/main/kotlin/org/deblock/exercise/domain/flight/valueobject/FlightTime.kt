package org.deblock.exercise.domain.flight.valueobject

import java.time.Instant
import java.time.LocalDateTime

sealed interface FlightTime {
    data class Local(val time: LocalDateTime) : FlightTime
    data class Utc(val time: Instant) : FlightTime
}
