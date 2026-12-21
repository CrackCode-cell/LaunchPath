package com.launchpath.security;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "app.security.clerk.enabled=true",
        "app.security.clerk.issuer=https://alert-ewe-3567.clerk.accounts.dev",
        "app.security.clerk.jwk-set-uri=https://alert-ewe-3567.clerk.accounts.dev/.well-known/jwks.json"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClerkSecurityIntegrationTest {

    private static final String ISSUER =
            "https://alert-ewe-3567.clerk.accounts.dev";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void configureJwtDecoder() {
        Instant now = Instant.now();

        Jwt studentJwt = Jwt.withTokenValue("student-test-token")
                .header("alg", "RS256")
                .subject("user_launchpath_test")
                .issuer(ISSUER)
                .issuedAt(now.minusSeconds(60))
                .expiresAt(now.plusSeconds(300))
                .build();

        when(jwtDecoder.decode("student-test-token"))
                .thenReturn(studentJwt);
    }

    @Test
    void anonymousVisitorsCannotAccessStudentRoutes() throws Exception {
        mockMvc.perform(get("/api/v1/student/profile"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void verifiedStudentsCanPassStudentAuthorization() throws Exception {
        mockMvc.perform(get("/api/v1/student/profile")
                        .header("Authorization", "Bearer student-test-token"))
                .andExpect(status().isNotFound());
    }

    @Test
    void verifiedStudentsCannotAccessAdminRoutes() throws Exception {
        mockMvc.perform(get("/api/v1/admin/opportunities/pending")
                        .header("Authorization", "Bearer student-test-token"))
                .andExpect(status().isForbidden());
    }
}
