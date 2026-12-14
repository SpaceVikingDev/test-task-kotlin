package org.deblock.exercise.domain.flight.valueobject

import java.math.BigDecimal
import java.math.RoundingMode

@JvmInline
value class Fare private constructor(val value: BigDecimal) : Comparable<Fare> {
    override fun compareTo(other: Fare): Int = value.compareTo(other.value)

    companion object {
        fun of(total: BigDecimal): Fare {
            require(total.signum() >= 0) { "Fare cannot be negative" }
            return Fare(total.setScale(2, RoundingMode.HALF_UP))
        }

        fun fromBreakdown(basePrice: BigDecimal, tax: BigDecimal, discountPercent: BigDecimal): Fare {
            require(basePrice.signum() >= 0 && tax.signum() >= 0) { "Price and tax cannot be negative" }
            require(discountPercent in BigDecimal.ZERO..BigDecimal("100")) { "Invalid discount percentage" }
            val discount = basePrice * discountPercent.movePointLeft(2)
            return of(basePrice - discount + tax)
        }
    }
}
