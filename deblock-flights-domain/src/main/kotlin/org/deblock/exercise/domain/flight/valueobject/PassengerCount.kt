package org.deblock.exercise.domain.flight.valueobject

@JvmInline
value class PassengerCount private constructor(val value: Int) {
    companion object {
        fun of(value: Int): PassengerCount {
            require(value in 1..4) { "Number of passengers must be between 1 and 4" }
            return PassengerCount(value)
        }
    }
}
