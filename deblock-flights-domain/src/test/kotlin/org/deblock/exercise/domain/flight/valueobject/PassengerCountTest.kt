package org.deblock.exercise.domain.flight.valueobject

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class PassengerCountTest {
    @ParameterizedTest
    @ValueSource(ints = [1, 2, 3, 4])
    fun `given an allowed group size when creating a passenger count then the size is preserved`(size: Int) {
        // Given / When
        val count = PassengerCount.of(size)

        // Then
        assertEquals(size, count.value)
    }

    @ParameterizedTest
    @ValueSource(ints = [-1, 0, 5])
    fun `given an invalid group size when creating a passenger count then it is rejected`(size: Int) {
        // Given / When / Then
        assertThrows<IllegalArgumentException> { PassengerCount.of(size) }
    }
}
