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

class AdminApiKeyFilterTest {

    private static AdminApiKeyFilter filterWithKey(String adminKey) {
        AdminApiKeyFilter filter = new AdminApiKeyFilter();
        ReflectionTestUtils.setField(filter, "expectedAdminKey", adminKey);
        return filter;
    }

    private static void doFilter(
            AdminApiKeyFilter filter,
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
        "no admin key configured, '', POST, /api/admin/certifications",
        "read outside admin, admin-secret, GET, /api/certifications",
        "write outside admin, admin-secret, POST, /api/quiz-sessions",
        "preflight, admin-secret, OPTIONS, /api/admin/certifications"
    })
    void requestOutsideTheCheck_continuesTheChainWithoutAKey(
            String reason, String configuredKey, String method, String path)
            throws ServletException, IOException {
        AdminApiKeyFilter filter = filterWithKey(configuredKey);
        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        doFilter(filter, request, response, chain);

        verify(chain).doFilter(request, response);
    }

    @Test
    void adminPath_missingHeader_returns401AndDoesNotContinueTheChain() throws ServletException, IOException {
        AdminApiKeyFilter filter = filterWithKey("admin-secret");
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/admin/certifications");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        doFilter(filter, request, response, chain);

        assertThat(response.getStatus()).isEqualTo(401);
        verify(chain, never()).doFilter(request, response);
    }

    @Test
    void adminPath_wrongHeader_returns401() throws ServletException, IOException {
        AdminApiKeyFilter filter = filterWithKey("admin-secret");
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/admin/certifications");
        request.addHeader("X-Admin-Key", "wrong-key");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        doFilter(filter, request, response, chain);

        assertThat(response.getStatus()).isEqualTo(401);
        verify(chain, never()).doFilter(request, response);
    }

    @Test
    void adminPath_correctHeader_continuesTheChain() throws ServletException, IOException {
        AdminApiKeyFilter filter = filterWithKey("admin-secret");
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/admin/certifications");
        request.addHeader("X-Admin-Key", "admin-secret");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        doFilter(filter, request, response, chain);

        verify(chain).doFilter(request, response);
    }
}
