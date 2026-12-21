package com.launchpath.security;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "app.security.clerk.enabled=true",
        "app.security.clerk.issuer=https://alert-ewe-3567.clerk.accounts.dev",
        "app.security.clerk.jwk-set-uri=https://alert-ewe-3567.clerk.accounts.dev/.well-known/jwks.json"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentControllerIntegrationTest {

    private static final String TOKEN = "student-test-token";
    private static final String USER_ID = "user_launchpath_test";
    private static final String ISSUER =
            "https://alert-ewe-3567.clerk.accounts.dev";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void setUp() {
        Jwt jwt = Jwt.withTokenValue(TOKEN)
                .header("alg", "RS256")
                .subject(USER_ID)
                .issuer(ISSUER)
                .build();

        when(jwtDecoder.decode(TOKEN)).thenReturn(jwt);
    }

    @Test
    void anonymousStudentCannotAccessOwnProfile() throws Exception {
        mockMvc.perform(get("/api/v1/student/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedStudentCanRetrieveOwnIdentity() throws Exception {
        mockMvc.perform(get("/api/v1/student/me")
                        .header(HttpHeaders.AUTHORIZATION,
                                "Bearer " + TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(USER_ID));
    }
}
