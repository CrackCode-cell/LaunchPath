package com.launchpath.opportunity;

import com.launchpath.organization.Organization;
import com.launchpath.organization.OrganizationRepository;
import com.launchpath.audit.ModerationAudit;
import com.launchpath.audit.ModerationAuditRepository;
import com.launchpath.audit.ModerationAudit;
import com.launchpath.audit.ModerationAuditRepository;
import com.launchpath.opportunity.dto.CreateOpportunityRequest;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Instant;
import java.time.Instant;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ModerationAuditIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OpportunityService opportunityService;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private ModerationAuditRepository auditRepository;

    private UUID createPendingOpportunity() {
        Organization organization = organizationRepository.save(
                new Organization(
                        "Audit Test Company",
                        "https://example.com",
                        "Organization for moderation audit tests"
                )
        );

        CreateOpportunityRequest request = new CreateOpportunityRequest(
                "Audit Test Software Engineering Internship",
                "Test opportunity for moderation history.",
                "Computer Science",
                OpportunityType.INTERNSHIP,
                WorkMode.REMOTE,
                organization.getId(),
                "https://example.com/internship",
                LocalDate.of(2027, 6, 30)
        );

        return opportunityService.create(request).id();
    }

    @Test
    @WithMockUser(username = "review-admin", roles = "ADMIN")
    void approvalCreatesAuditRecordWithCorrectAdmin() throws Exception {
        UUID opportunityId = createPendingOpportunity();

        mockMvc.perform(
                patch("/api/v1/admin/opportunities/{id}/approve", opportunityId)
        )
                .andExpect(status().isOk());

        mockMvc.perform(
                get("/api/v1/admin/opportunities/{id}/history", opportunityId)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].opportunityId").value(opportunityId.toString()))
                .andExpect(jsonPath("$.content[0].opportunityTitle")
                        .value("Audit Test Software Engineering Internship"))
                .andExpect(jsonPath("$.content[0].previousStatus").value("PENDING"))
                .andExpect(jsonPath("$.content[0].newStatus").value("APPROVED"))
                .andExpect(jsonPath("$.content[0].reviewedBy").value("review-admin"))
                .andExpect(jsonPath("$.content[0].reviewedAt").exists());
    }

    @Test
    @WithMockUser(username = "rejection-admin", roles = "ADMIN")
    void rejectionCreatesAuditRecordWithCorrectAdmin() throws Exception {
        UUID opportunityId = createPendingOpportunity();

        mockMvc.perform(
                patch("/api/v1/admin/opportunities/{id}/reject", opportunityId)
        )
                .andExpect(status().isOk());

        mockMvc.perform(
                get("/api/v1/admin/opportunities/{id}/history", opportunityId)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].previousStatus").value("PENDING"))
                .andExpect(jsonPath("$.content[0].newStatus").value("REJECTED"))
                .andExpect(jsonPath("$.content[0].reviewedBy").value("rejection-admin"))
                .andExpect(jsonPath("$.content[0].reviewedAt").exists());
    }


    @Test
    @WithMockUser(username = "pagination-admin", roles = "ADMIN")
    void moderationHistoryReturnsCorrectPagesInNewestFirstOrder() throws Exception {
        UUID opportunityId = createPendingOpportunity();

        auditRepository.save(new ModerationAudit(
                opportunityId,
                "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING,
                ReviewStatus.APPROVED,
                "admin-one",
                Instant.parse("2026-12-15T10:00:00Z")
        ));

        auditRepository.save(new ModerationAudit(
                opportunityId,
                "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING,
                ReviewStatus.REJECTED,
                "admin-two",
                Instant.parse("2026-12-16T10:00:00Z")
        ));

        auditRepository.save(new ModerationAudit(
                opportunityId,
                "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING,
                ReviewStatus.APPROVED,
                "admin-three",
                Instant.parse("2026-12-17T10:00:00Z")
        ));

        mockMvc.perform(
                get("/api/v1/admin/opportunities/{id}/history", opportunityId)
                        .param("page", "0")
                        .param("size", "2")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.last").value(false))
                .andExpect(jsonPath("$.content[0].reviewedBy").value("admin-three"))
                .andExpect(jsonPath("$.content[1].reviewedBy").value("admin-two"));

        mockMvc.perform(
                get("/api/v1/admin/opportunities/{id}/history", opportunityId)
                        .param("page", "1")
                        .param("size", "2")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.last").value(true))
                .andExpect(jsonPath("$.content[0].reviewedBy").value("admin-one"));
    }


    @Test
    @WithMockUser(username = "history-admin", roles = "ADMIN")
    void moderationHistorySupportsPaginationAndNewestFirstOrdering() throws Exception {
        UUID opportunityId = createPendingOpportunity();

        auditRepository.save(new ModerationAudit(
                opportunityId,
                "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING,
                ReviewStatus.APPROVED,
                "admin-one",
                Instant.parse("2026-12-15T10:00:00Z")
        ));

        auditRepository.save(new ModerationAudit(
                opportunityId,
                "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING,
                ReviewStatus.REJECTED,
                "admin-two",
                Instant.parse("2026-12-16T10:00:00Z")
        ));

        auditRepository.save(new ModerationAudit(
                opportunityId,
                "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING,
                ReviewStatus.APPROVED,
                "admin-three",
                Instant.parse("2026-12-17T10:00:00Z")
        ));

        mockMvc.perform(
                get("/api/v1/admin/opportunities/{id}/history", opportunityId)
                        .param("page", "0")
                        .param("size", "2")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.last").value(false))
                .andExpect(jsonPath("$.content[0].reviewedBy").value("admin-three"))
                .andExpect(jsonPath("$.content[1].reviewedBy").value("admin-two"));

        mockMvc.perform(
                get("/api/v1/admin/opportunities/{id}/history", opportunityId)
                        .param("page", "1")
                        .param("size", "2")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.last").value(true))
                .andExpect(jsonPath("$.content[0].reviewedBy").value("admin-one"));
    }

    @Test
    @WithMockUser(username = "filter-admin", roles = "ADMIN")
    void moderationHistoryCanFilterByReviewerAndDecision() throws Exception {
        UUID opportunityId = createPendingOpportunity();

        auditRepository.save(new ModerationAudit(
                opportunityId, "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING, ReviewStatus.APPROVED,
                "admin-one", Instant.parse("2026-12-15T10:00:00Z")
        ));
        auditRepository.save(new ModerationAudit(
                opportunityId, "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING, ReviewStatus.REJECTED,
                "admin-two", Instant.parse("2026-12-16T10:00:00Z")
        ));
        auditRepository.save(new ModerationAudit(
                opportunityId, "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING, ReviewStatus.APPROVED,
                "admin-three", Instant.parse("2026-12-17T10:00:00Z")
        ));

        mockMvc.perform(
                get("/api/v1/admin/opportunities/{id}/history", opportunityId)
                        .param("reviewedBy", "ADMIN-TWO")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].reviewedBy").value("admin-two"));

        mockMvc.perform(
                get("/api/v1/admin/opportunities/{id}/history", opportunityId)
                        .param("decision", "APPROVED")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        mockMvc.perform(
                get("/api/v1/admin/opportunities/{id}/history", opportunityId)
                        .param("reviewedBy", "admin-three")
                        .param("decision", "APPROVED")
                        .param("page", "0")
                        .param("size", "1")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].reviewedBy").value("admin-three"));

        mockMvc.perform(
                get("/api/v1/admin/opportunities/{id}/history", opportunityId)
                        .param("reviewedBy", "unknown-admin")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void anonymousUserCannotAccessModerationHistory() throws Exception {
        UUID opportunityId = createPendingOpportunity();

        mockMvc.perform(
                get("/api/v1/admin/opportunities/{id}/history", opportunityId)
                        
        )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void regularUserCannotAccessModerationHistory() throws Exception {
        UUID opportunityId = createPendingOpportunity();

        mockMvc.perform(
                get("/api/v1/admin/opportunities/{id}/history", opportunityId)
                        .with(user("regular-user").roles("USER"))
        )
                .andExpect(status().isForbidden());
    }
    @Test
    @WithMockUser(username = "summary-admin", roles = "ADMIN")
    void adminSummaryReturnsReviewStatusCounts() throws Exception {
        UUID pendingId = createPendingOpportunity();
        UUID approvedId = createPendingOpportunity();
        UUID rejectedId = createPendingOpportunity();

        opportunityService.approve(approvedId);
        opportunityService.reject(rejectedId);

        mockMvc.perform(get("/api/v1/admin/opportunities/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pending").value(1))
                .andExpect(jsonPath("$.approved").value(1))
                .andExpect(jsonPath("$.rejected").value(1));
    }


    @Test
    @WithMockUser(username = "global-history-admin", roles = "ADMIN")
    void globalModerationHistorySupportsPaginationAndNewestFirstOrdering() throws Exception {
        UUID opportunityId = createPendingOpportunity();

        auditRepository.save(new ModerationAudit(
                opportunityId,
                "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING,
                ReviewStatus.APPROVED,
                "global-admin-one",
                Instant.parse("2026-12-15T10:00:00Z")
        ));

        auditRepository.save(new ModerationAudit(
                opportunityId,
                "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING,
                ReviewStatus.REJECTED,
                "global-admin-two",
                Instant.parse("2026-12-16T10:00:00Z")
        ));

        auditRepository.save(new ModerationAudit(
                opportunityId,
                "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING,
                ReviewStatus.APPROVED,
                "global-admin-three",
                Instant.parse("2026-12-17T10:00:00Z")
        ));

        mockMvc.perform(
                get("/api/v1/admin/opportunities/history")
                        .param("page", "0")
                        .param("size", "2")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].reviewedBy").value("global-admin-three"))
                .andExpect(jsonPath("$.content[1].reviewedBy").value("global-admin-two"));

        mockMvc.perform(
                get("/api/v1/admin/opportunities/history")
                        .param("page", "1")
                        .param("size", "2")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].reviewedBy").value("global-admin-one"));
    }

    @Test
    @WithMockUser(username = "global-filter-admin", roles = "ADMIN")
    void globalModerationHistorySupportsCombinedReviewerAndDecisionFilters() throws Exception {
        UUID opportunityId = createPendingOpportunity();

        auditRepository.save(new ModerationAudit(
                opportunityId,
                "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING,
                ReviewStatus.APPROVED,
                "global-admin-one",
                Instant.parse("2026-12-15T10:00:00Z")
        ));

        auditRepository.save(new ModerationAudit(
                opportunityId,
                "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING,
                ReviewStatus.REJECTED,
                "global-admin-two",
                Instant.parse("2026-12-16T10:00:00Z")
        ));

        auditRepository.save(new ModerationAudit(
                opportunityId,
                "Audit Test Software Engineering Internship",
                ReviewStatus.PENDING,
                ReviewStatus.APPROVED,
                "global-admin-three",
                Instant.parse("2026-12-17T10:00:00Z")
        ));

        mockMvc.perform(
                get("/api/v1/admin/opportunities/history")
                        .param("reviewedBy", "GLOBAL-ADMIN-THREE")
                        .param("decision", "APPROVED")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].reviewedBy").value("global-admin-three"))
                .andExpect(jsonPath("$.content[0].newStatus").value("APPROVED"));
    }

}
