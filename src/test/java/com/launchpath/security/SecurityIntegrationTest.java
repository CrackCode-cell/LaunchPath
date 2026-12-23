package com.launchpath.security;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void publicListingsAllowAnonymousVisitors() throws Exception {
        mockMvc.perform(get("/api/v1/opportunities"))
                .andExpect(status().isOk());
    }

    @Test
    void publicOrganizationListingsAllowAnonymousVisitors() throws Exception {
        mockMvc.perform(get("/api/v1/organizations"))
                .andExpect(status().isOk());
    }

    @Test
    void anonymousVisitorsCannotCreateOpportunities() throws Exception {
        mockMvc.perform(post("/api/v1/opportunities"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anonymousVisitorsCannotUpdateOpportunities() throws Exception {
        mockMvc.perform(put("/api/v1/opportunities/{id}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anonymousVisitorsCannotDeleteOpportunities() throws Exception {
        mockMvc.perform(delete("/api/v1/opportunities/{id}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anonymousVisitorsCannotCreateOrganizations() throws Exception {
        mockMvc.perform(post("/api/v1/organizations"))
                .andExpect(status().isUnauthorized());
    }


    @Test
    void anonymousVisitorsCannotRegisterAnOwnedOrganization() throws Exception {
        mockMvc.perform(post("/api/v1/organizations/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Private Organization",
                                    "website": "https://example.com",
                                    "description": "Private test organization"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anonymousVisitorsCannotAccessTheirPrivateOrganizationDashboard()
            throws Exception {
        mockMvc.perform(get("/api/v1/organizations/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/organizations/me/opportunities"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedStudentCanRegisterAnOwnedOrganization() throws Exception {
        mockMvc.perform(post("/api/v1/organizations/register")
                        .with(jwt()
                                .jwt(token -> token.subject("clerk-test-owner"))
                                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Clerk-Owned Test Organization",
                                    "website": "https://example.com",
                                    "description": "Registered by an authenticated student"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name")
                        .value("Clerk-Owned Test Organization"));
    }

    @Test
    void anonymousVisitorsCannotAccessAdminQueue() throws Exception {
        mockMvc.perform(get("/api/v1/admin/opportunities/pending"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void nonAdminUsersCannotAccessAdminQueue() throws Exception {
        mockMvc.perform(get("/api/v1/admin/opportunities/pending"))
                .andExpect(status().isForbidden());
    }


    @Test
    void validAdminBasicCredentialsCanAccessAdminQueue() throws Exception {
        mockMvc.perform(get("/api/v1/admin/opportunities/pending")
                        .with(httpBasic(
                                "launchpath-admin",
                                "local-dev-password-change-me"
                        )))
                .andExpect(status().isOk());
    }

    @Test
    void invalidAdminBasicCredentialsAreRejected() throws Exception {
        mockMvc.perform(get("/api/v1/admin/opportunities/pending")
                        .with(httpBasic(
                                "launchpath-admin",
                                "incorrect-password"
                        )))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminsCanAccessAdminQueue() throws Exception {
        mockMvc.perform(get("/api/v1/admin/opportunities/pending"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminsCanCreateOrganizations() throws Exception {
        mockMvc.perform(post("/api/v1/organizations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Security Test Organization",
                                    "website": "https://example.com",
                                    "description": "Created during security integration testing"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name")
                        .value("Security Test Organization"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminsCanCreateOpportunitiesForExistingOrganizations()
            throws Exception {

        MvcResult organizationResult = mockMvc.perform(
                        post("/api/v1/organizations")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "name": "LaunchPath Test Organization",
                                            "website": "https://example.com",
                                            "description": "Test organization"
                                        }
                                        """))
                .andExpect(status().isCreated())
                .andReturn();

        String organizationId = objectMapper
                .readTree(organizationResult.getResponse().getContentAsString())
                .get("id")
                .asText();

        mockMvc.perform(post("/api/v1/opportunities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Software Engineering Intern",
                                    "description": "A security integration test opportunity",
                                    "field": "Software Engineering",
                                    "opportunityType": "INTERNSHIP",
                                    "workMode": "REMOTE",
                                    "organizationId": "%s",
                                    "applicationUrl": "https://example.com/apply"
                                }
                                """.formatted(organizationId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title")
                        .value("Software Engineering Intern"))
                .andExpect(jsonPath("$.organizationName")
                        .value("LaunchPath Test Organization"))
                .andExpect(jsonPath("$.reviewStatus").value("PENDING"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminsCanReachOpportunityUpdateEndpoint() throws Exception {
        mockMvc.perform(put("/api/v1/opportunities/{id}", UUID.randomUUID()))
                .andExpect(status().isBadRequest());
    }
}
