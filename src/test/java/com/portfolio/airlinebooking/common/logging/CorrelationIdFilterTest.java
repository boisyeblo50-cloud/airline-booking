package com.portfolio.airlinebooking.common.logging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    private String responseIdFor(String incoming) throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader(CorrelationIdFilter.HEADER, incoming);
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response.getHeader(CorrelationIdFilter.HEADER);
    }

    @Test
    void keepsValidId() throws Exception {
        assertEquals("test-123", responseIdFor("test-123"));
    }

    @Test
    void replacesUnsafeId() throws Exception {
        assertNotEquals("bad id!", responseIdFor("bad id!"));
    }
}