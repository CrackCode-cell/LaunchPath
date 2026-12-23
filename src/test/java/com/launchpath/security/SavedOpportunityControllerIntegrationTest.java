package com.launchpath.security;

import com.launchpath.opportunity.*;
import com.launchpath.opportunity.dto.CreateOpportunityRequest;
import com.launchpath.organization.Organization;
import com.launchpath.organization.OrganizationRepository;

import com.launchpath.student.SavedOpportunityService;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "app.security.clerk.enabled=true",
    "app.security.clerk.issuer=https://alert-ewe-3567.clerk.accounts.dev",
    "app.security.clerk.jwk-set-uri=https://alert-ewe-3567.clerk.accounts.dev/.well-known/jwks.json"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SavedOpportunityControllerIntegrationTest {

    private static final String TOKEN_A = "saved-student-token-a";
    private static final String TOKEN_B = "saved-student-token-b";

    private static final String STUDENT_A = "user_saved_student_a";
    private static final String STUDENT_B = "user_saved_student_b";

    private static final String ISSUER =
        "https://alert-ewe-3567.clerk.accounts.dev";

    private static final String BASE_URL =
        "/api/v1/student/me/saved-opportunities";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OpportunityService opportunityService;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private SavedOpportunityService savedOpportunityService;

    @MockBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void setUp() {
        Instant now = Instant.now();

        Jwt studentA = Jwt.withTokenValue(TOKEN_A)
            .header("alg", "RS256")
            .subject(STUDENT_A)
            .issuer(ISSUER)
            .issuedAt(now.minusSeconds(60))
            .expiresAt(now.plusSeconds(300))
            .build();

        Jwt studentB = Jwt.withTokenValue(TOKEN_B)
            .header("alg", "RS256")
            .subject(STUDENT_B)
            .issuer(ISSUER)
            .issuedAt(now.minusSeconds(60))
            .expiresAt(now.plusSeconds(300))
            .build();

        when(jwtDecoder.decode(TOKEN_A)).thenReturn(studentA);
        when(jwtDecoder.decode(TOKEN_B)).thenReturn(studentB);
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private UUID createApprovedOpportunity() {
        Organization organization = organizationRepository.save(
            new Organization(
                "Saved Controller Test Organization",
                "https://example.com",
                "Controller integration test organization"
            )
        );

        CreateOpportunityRequest request =
            new CreateOpportunityRequest(
                "Controller Integration Test Internship",
                "Testing saved opportunity HTTP endpoints.",
                "Computer Science",
                OpportunityType.INTERNSHIP,
                WorkMode.REMOTE,
                organization.getId(),
                "https://example.com/apply",
                LocalDate.of(2027, 6, 15)
            );

        OpportunityResponse created =
            opportunityService.create(request);

        opportunityService.approve(created.id());

        return created.id();
    }

    @Test
    void anonymousStudentCannotAccessSavedOpportunities()
            throws Exception {

        mockMvc.perform(get(BASE_URL))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedStudentCanSaveAndRetrieveOpportunity()
            throws Exception {

        UUID opportunityId = createApprovedOpportunity();

        mockMvc.perform(put(BASE_URL + "/" + opportunityId)
                .header(HttpHeaders.AUTHORIZATION, bearer(TOKEN_A)))
            .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL)
                .header(HttpHeaders.AUTHORIZATION, bearer(TOKEN_A)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(opportunityId.toString()))
            .andExpect(jsonPath("$[0].title")
                .value("Controller Integration Test Internship"));
    }

    @Test
    void duplicateSaveDoesNotCreateDuplicateEntries()
            throws Exception {

        UUID opportunityId = createApprovedOpportunity();

        mockMvc.perform(put(BASE_URL + "/" + opportunityId)
                .header(HttpHeaders.AUTHORIZATION, bearer(TOKEN_A)))
            .andExpect(status().isNoContent());

        mockMvc.perform(put(BASE_URL + "/" + opportunityId)
                .header(HttpHeaders.AUTHORIZATION, bearer(TOKEN_A)))
            .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL)
                .header(HttpHeaders.AUTHORIZATION, bearer(TOKEN_A)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void studentsCannotSeeAnotherStudentsSavedOpportunities()
            throws Exception {

        UUID opportunityId = createApprovedOpportunity();

        mockMvc.perform(put(BASE_URL + "/" + opportunityId)
                .header(HttpHeaders.AUTHORIZATION, bearer(TOKEN_A)))
            .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL)
                .header(HttpHeaders.AUTHORIZATION, bearer(TOKEN_B)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void studentCannotRemoveAnotherStudentsSavedOpportunity()
            throws Exception {

        UUID opportunityId = createApprovedOpportunity();

        mockMvc.perform(put(BASE_URL + "/" + opportunityId)
                .header(HttpHeaders.AUTHORIZATION, bearer(TOKEN_A)))
            .andExpect(status().isNoContent());

        mockMvc.perform(delete(BASE_URL + "/" + opportunityId)
                .header(HttpHeaders.AUTHORIZATION, bearer(TOKEN_B)))
            .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL)
                .header(HttpHeaders.AUTHORIZATION, bearer(TOKEN_A)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1));
    }
}
