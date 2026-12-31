package com.example.booksapi.security;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @AfterEach
    void clearMdc() {
        MDC.remove("correlationId");
    }

    @Test
    void echoesProvidedSafeCorrelationIdAndClearsMdc() throws Exception {
        String correlationId = "request-123";
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/books");
        request.addHeader("X-Correlation-Id", correlationId);
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            assertEquals(correlationId, MDC.get("correlationId"));
            assertEquals(correlationId, ((HttpServletResponse) servletResponse).getHeader("X-Correlation-Id"));
        });

        assertNull(MDC.get("correlationId"));
    }

    @Test
    void replacesUnsafeCorrelationIdWithUuidAndClearsMdc() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/books");
        request.addHeader("X-Correlation-Id", "invalid\nvalue");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            String correlationId = ((HttpServletResponse) servletResponse).getHeader("X-Correlation-Id");
            assertNotNull(correlationId);
            assertEquals(correlationId, MDC.get("correlationId"));
            UUID.fromString(correlationId);
        });

        assertNull(MDC.get("correlationId"));
    }
}
