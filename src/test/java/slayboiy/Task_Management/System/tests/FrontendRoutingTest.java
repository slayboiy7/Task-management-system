package slayboiy.Task_Management.System.tests;

import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import slayboiy.Task_Management.System.frontend.FrontendController;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import slayboiy.Task_Management.System.exception.ErrorResponseFactory;
import slayboiy.Task_Management.System.security.CustomUserDetailsService;
import slayboiy.Task_Management.System.security.JwtService;
import slayboiy.Task_Management.System.security.RestAccessDeniedHandler;
import slayboiy.Task_Management.System.security.RestAuthenticationEntryPoint;
import slayboiy.Task_Management.System.security.SecurityConfig;
import slayboiy.Task_Management.System.security.TokenRevocationService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FrontendController.class)
@Import({SecurityConfig.class, RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class, ErrorResponseFactory.class})
class FrontendRoutingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private TokenRevocationService tokenRevocationService;

    @ParameterizedTest
    @ValueSource(strings = {"/", "/login", "/register", "/calendar", "/admin", "/category/DONE"})
    void servesFrontendRoutesWithoutAuthentication(String path) throws Exception {
        mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/tasks", "/api/admin/dashboard"})
    void keepsApiRoutesProtected(String path) throws Exception {
        mockMvc.perform(get(path))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Unauthorized"));
    }
}
