package org.deblock.exercise.domain.flight.valueobject

@JvmInline
value class AirportCode private constructor(val value: String) {
    companion object {
        private val IATA = Regex("[A-Z]{3}")

        fun of(value: String): AirportCode {
            require(IATA.matches(value)) { "Airport codes must contain three uppercase letters" }
            return AirportCode(value)
        }
    }
}
