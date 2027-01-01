package com.alderichoarau.azurequiz.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

class ApiKeyFilterTest {

    private static ApiKeyFilter filterWithKey(String apiKey) {
        ApiKeyFilter filter = new ApiKeyFilter();
        ReflectionTestUtils.setField(filter, "expectedApiKey", apiKey);
        return filter;
    }

    // doFilterInternal declares checked exceptions it never actually throws in these
    // scenarios -- wrapping keeps every test method's signature free of `throws`.
    private static void doFilter(
            ApiKeyFilter filter,
            MockHttpServletRequest request,
            MockHttpServletResponse response,
            FilterChain chain) {
        try {
            filter.doFilterInternal(request, response, chain);
        } catch (ServletException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "no key configured, '', GET, /api/certifications",
        "path outside the API, secret-key, GET, /actuator/health",
        "preflight, secret-key, OPTIONS, /api/certifications"
    })
    void requestOutsideTheCheck_continuesTheChainWithoutAKey(
            String reason, String configuredKey, String method, String path)
            throws ServletException, IOException {
        ApiKeyFilter filter = filterWithKey(configuredKey);
        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        doFilter(filter, request, response, chain);

        verify(chain).doFilter(request, response);
    }

    @Test
    void apiPath_missingHeader_returns401AndDoesNotContinueTheChain() throws ServletException, IOException {
        ApiKeyFilter filter = filterWithKey("secret-key");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/certifications");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        doFilter(filter, request, response, chain);

        assertThat(response.getStatus()).isEqualTo(401);
        verify(chain, never()).doFilter(request, response);
    }

    @Test
    void apiPath_wrongHeader_returns401() throws ServletException, IOException {
        ApiKeyFilter filter = filterWithKey("secret-key");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/certifications");
        request.addHeader("X-Api-Key", "wrong-key");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        doFilter(filter, request, response, chain);

        assertThat(response.getStatus()).isEqualTo(401);
        verify(chain, never()).doFilter(request, response);
    }

    @Test
    void apiPath_correctHeader_continuesTheChain() throws ServletException, IOException {
        ApiKeyFilter filter = filterWithKey("secret-key");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/certifications");
        request.addHeader("X-Api-Key", "secret-key");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        doFilter(filter, request, response, chain);

        verify(chain).doFilter(request, response);
    }
}
