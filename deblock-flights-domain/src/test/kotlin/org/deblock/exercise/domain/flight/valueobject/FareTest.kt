package org.deblock.exercise.domain.flight.valueobject

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.math.BigDecimal
import kotlin.math.sign

class FareTest {
    @ParameterizedTest
    @CsvSource("9.99, 10.00, -1", "10.004, 10.00, 0", "10.005, 10.00, 1")
    fun `given two fares when comparing them then their rounded totals determine the order`(
        first: BigDecimal,
        second: BigDecimal,
        expectedOrder: Int
    ) {
        // Given
        val left = Fare.of(first)
        val right = Fare.of(second)

        // When
        val order = left.compareTo(right)

        // Then
        assertEquals(expectedOrder, order.sign)
    }

    @ParameterizedTest
    @CsvSource("0, 0.00", "12, 12.00", "2.344, 2.34", "2.345, 2.35", "9.999, 10.00")
    fun `given a total price when creating a fare then it is rounded half up to two decimals`(price: String, expected: String) {
        // Given
        val total = price.toBigDecimal()

        // When
        val fare = Fare.of(total)

        // Then
        assertEquals(expected.toBigDecimal(), fare.value)
    }

    @Test
    fun `given a negative total when creating a fare then it is rejected before rounding`() {
        // Given
        val total = "-0.001".toBigDecimal()

        // When / Then
        assertThrows<IllegalArgumentException> { Fare.of(total) }
    }

    @ParameterizedTest
    @CsvSource(
        "100, 8, 0, 108.00",
        "100, 8, 100, 8.00",
        "100, 8, 12.5, 95.50",
        "10.05, 2, 10, 11.05",
        "10.004, 0.004, 0, 10.01",
        "12.345, 0.004, 50, 6.18"
    )
    fun `given a discount when calculating the total then tax is added before rounding once`(
        price: BigDecimal,
        tax: BigDecimal,
        discount: BigDecimal,
        expected: BigDecimal
    ) {
        // Given / When
        val fare = Fare.fromBreakdown(basePrice = price, tax = tax, discountPercent = discount)

        // Then
        assertEquals(expected, fare.value)
    }

    @ParameterizedTest
    @CsvSource("-1, 2, 0", "10, -1, 0", "10, 2, -1", "10, 2, 101")
    fun `given invalid price components when calculating the total then the fare is rejected`(
        price: BigDecimal,
        tax: BigDecimal,
        discount: BigDecimal
    ) {
        // Given / When / Then
        assertThrows<IllegalArgumentException> {
            Fare.fromBreakdown(basePrice = price, tax = tax, discountPercent = discount)
        }
    }
}
