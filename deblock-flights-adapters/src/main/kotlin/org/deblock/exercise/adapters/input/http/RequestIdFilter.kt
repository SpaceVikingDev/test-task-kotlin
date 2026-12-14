package org.deblock.exercise.adapters.input.http

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.deblock.exercise.adapters.shared.RequestId
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.util.UUID

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class RequestIdFilter : OncePerRequestFilter() {
    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, filterChain: FilterChain) {
        val id = request.getHeader(RequestId.HEADER)?.takeIf { VALID_ID.matches(it) } ?: UUID.randomUUID().toString()
        response.setHeader(RequestId.HEADER, id)
        RequestId.withId(id) { filterChain.doFilter(request, response) }
    }

    private companion object {
        val VALID_ID = Regex("[a-zA-Z0-9._:-]{1,128}")
    }
}
