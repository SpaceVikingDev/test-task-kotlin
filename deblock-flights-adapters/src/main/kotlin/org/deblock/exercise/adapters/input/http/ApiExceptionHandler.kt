package org.deblock.exercise.adapters.input.http

import org.deblock.exercise.application.flight.exception.NoSuppliersAvailableException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ApiExceptionHandler {
    private val logger = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler
    fun invalidSearch(error: IllegalArgumentException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, error.message ?: "Invalid search criteria")

    @ExceptionHandler
    fun suppliersUnavailable(error: NoSuppliersAvailableException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, error.message ?: "Search unavailable")

    @ExceptionHandler
    fun unexpected(error: Exception): ProblemDetail {
        logger.error("Unexpected failure", error)
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error")
    }
}
