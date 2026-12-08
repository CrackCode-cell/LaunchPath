package com.launchpath.opportunity;

import com.launchpath.opportunity.dto.CreateOpportunityRequest;
import com.launchpath.organization.Organization;
import com.launchpath.organization.OrganizationRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@WithMockUser(roles = "ADMIN")
class AdminOpportunityControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OpportunityService opportunityService;

    @Autowired
    private OrganizationRepository organizationRepository;

    private CreateOpportunityRequest createRequest() {
        Organization organization = organizationRepository.save(
                new Organization(
                        "Admin Controller Test Organization",
                        "https://example.com",
                        "Organization for admin endpoint tests"
                )
        );

        return new CreateOpportunityRequest(
                "Admin Controller Test Intern",
                "Testing administrative review endpoints.",
                "Computer Science",
                OpportunityType.INTERNSHIP,
                WorkMode.REMOTE,
                organization.getId(),
                "https://example.com/internship",
                LocalDate.of(2027, 6, 15)
        );
    }

    @Test
    void pendingEndpointReturnsOnlyPendingOpportunities() throws Exception {
        OpportunityResponse first =
                opportunityService.create(createRequest());

        OpportunityResponse second =
                opportunityService.create(createRequest());

        opportunityService.approve(first.id());

        mockMvc.perform(get("/api/v1/admin/opportunities/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id")
                        .value(second.id().toString()))
                .andExpect(jsonPath("$.content[0].reviewStatus")
                        .value("PENDING"));
    }

    @Test
    void approveEndpointApprovesPendingOpportunity() throws Exception {
        OpportunityResponse created =
                opportunityService.create(createRequest());

        mockMvc.perform(patch(
                        "/api/v1/admin/opportunities/{id}/approve",
                        created.id()
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value(created.id().toString()))
                .andExpect(jsonPath("$.reviewStatus")
                        .value("APPROVED"));
    }

    @Test
    void rejectEndpointRejectsPendingOpportunity() throws Exception {
        OpportunityResponse created =
                opportunityService.create(createRequest());

        mockMvc.perform(patch(
                        "/api/v1/admin/opportunities/{id}/reject",
                        created.id()
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value(created.id().toString()))
                .andExpect(jsonPath("$.reviewStatus")
                        .value("REJECTED"));
    }

    @Test
    void approveEndpointRejectsAlreadyReviewedOpportunity()
            throws Exception {
        OpportunityResponse created =
                opportunityService.create(createRequest());

        opportunityService.approve(created.id());

        mockMvc.perform(patch(
                        "/api/v1/admin/opportunities/{id}/approve",
                        created.id()
                ))
                .andExpect(status().isConflict());
    }

    @Test
    void publicListingsReturnOnlyApprovedOpportunities()
            throws Exception {
        OpportunityResponse pending =
                opportunityService.create(createRequest());

        OpportunityResponse rejected =
                opportunityService.create(createRequest());

        OpportunityResponse approved =
                opportunityService.create(createRequest());

        opportunityService.reject(rejected.id());
        opportunityService.approve(approved.id());

        mockMvc.perform(get("/api/v1/opportunities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id")
                        .value(approved.id().toString()))
                .andExpect(jsonPath("$.content[0].reviewStatus")
                        .value("APPROVED"));
    }

    @Test
    void publicLookupReturnsNotFoundForPendingOpportunity()
            throws Exception {
        OpportunityResponse pending =
                opportunityService.create(createRequest());

        mockMvc.perform(get(
                        "/api/v1/opportunities/{id}",
                        pending.id()
                ))
                .andExpect(status().isNotFound());
    }

    @Test
    void publicLookupReturnsNotFoundForRejectedOpportunity()
            throws Exception {
        OpportunityResponse rejected =
                opportunityService.create(createRequest());

        opportunityService.reject(rejected.id());

        mockMvc.perform(get(
                        "/api/v1/opportunities/{id}",
                        rejected.id()
                ))
                .andExpect(status().isNotFound());
    }
}
