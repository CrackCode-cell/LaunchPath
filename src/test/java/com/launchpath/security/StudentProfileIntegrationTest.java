package com.launchpath.security;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.launchpath.student.StudentProfileRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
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
class StudentProfileIntegrationTest {

    private static final String TOKEN = "student-profile-test-token";
    private static final String USER_ID = "user_launchpath_profile_test";
    private static final String ISSUER =
            "https://alert-ewe-3567.clerk.accounts.dev";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentProfileRepository profileRepository;

    @MockBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void setUp() {
        profileRepository.deleteAll();

        Jwt jwt = Jwt.withTokenValue(TOKEN)
                .header("alg", "RS256")
                .subject(USER_ID)
                .issuer(ISSUER)
                .build();

        when(jwtDecoder.decode(TOKEN)).thenReturn(jwt);
    }

    @Test
    void newStudentReceivesEmptyProfile() throws Exception {
        mockMvc.perform(get("/api/v1/student/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(USER_ID))
                .andExpect(jsonPath("$.displayName").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void studentCanCreateProfile() throws Exception {
        String request = """
                {
                    "displayName": "LaunchPath Student",
                    "school": "University of Washington",
                    "classYear": "freshman",
                    "major": "Computer Science"
                }
                """;

        mockMvc.perform(put("/api/v1/student/me/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(USER_ID))
                .andExpect(jsonPath("$.displayName").value("LaunchPath Student"))
                .andExpect(jsonPath("$.school").value("University of Washington"))
                .andExpect(jsonPath("$.classYear").value("FRESHMAN"))
                .andExpect(jsonPath("$.major").value("Computer Science"));
    }

    @Test
    void studentCanUpdateExistingProfile() throws Exception {
        String firstRequest = """
                {
                    "displayName": "First Name",
                    "school": "First School",
                    "classYear": "freshman",
                    "major": "Computer Science"
                }
                """;

        String updatedRequest = """
                {
                    "displayName": "Updated Name",
                    "school": "Updated School",
                    "classYear": "sophomore",
                    "major": "Computer Engineering"
                }
                """;

        mockMvc.perform(put("/api/v1/student/me/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstRequest))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/student/me/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Updated Name"))
                .andExpect(jsonPath("$.school").value("Updated School"))
                .andExpect(jsonPath("$.classYear").value("SOPHOMORE"))
                .andExpect(jsonPath("$.major").value("Computer Engineering"));

        org.junit.jupiter.api.Assertions.assertEquals(
                1, profileRepository.count());
    }

    @Test
    void profileRequestRejectsBlankDisplayName() throws Exception {
        String request = """
                {
                    "displayName": "   ",
                    "school": "University of Washington"
                }
                """;

        mockMvc.perform(put("/api/v1/student/me/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void anonymousStudentCannotUpdateProfile() throws Exception {
        String request = """
                {
                    "displayName": "Unauthorized Student"
                }
                """;

        mockMvc.perform(put("/api/v1/student/me/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isUnauthorized());
    }
}
