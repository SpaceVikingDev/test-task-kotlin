package org.deblock.exercise.adapters.output.http.toughjet

import java.time.LocalDate

internal data class ToughJetRequest(
    val from: String,
    val to: String,
    val outboundDate: LocalDate,
    val inboundDate: LocalDate,
    val numberOfAdults: Int
)
