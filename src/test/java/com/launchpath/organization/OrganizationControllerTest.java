package com.launchpath.organization;

import com.launchpath.config.SecurityConfig;
import com.launchpath.common.PageResponse;
import com.launchpath.exception.GlobalExceptionHandler;
import com.launchpath.opportunity.OpportunityResponse;
import com.launchpath.opportunity.OpportunityService;

import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrganizationController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
@WithMockUser(roles = "ADMIN")
class OrganizationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrganizationService organizationService;

    @MockBean
    private OpportunityService opportunityService;

    private final UUID organizationId =
            UUID.fromString("5bf3ee84-9006-4cc1-9329-a314a85e7a12");

    private final UUID opportunityId =
            UUID.fromString("0b0f081d-c4ae-463c-9a05-e1b0e061f006");

    @Test
    void findAllReturnsPaginatedOrganizations() throws Exception {

        OrganizationResponse organization = new OrganizationResponse(
                organizationId,
                "LaunchPath Test Organization",
                "https://example.com",
                "A test organization"
        );

        PageResponse<OrganizationResponse> response =
                new PageResponse<>(
                        List.of(organization),
                        0,
                        10,
                        1,
                        1,
                        true
                );

        when(organizationService.findAll(0, 10))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/organizations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id")
                        .value(organizationId.toString()))
                .andExpect(jsonPath("$.content[0].name")
                        .value("LaunchPath Test Organization"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.last").value(true));

        verify(organizationService).findAll(0, 10);
    }

    @Test
    void findAllAcceptsCustomPaginationParameters() throws Exception {

        when(organizationService.findAll(1, 5))
                .thenReturn(new PageResponse<>(
                        List.of(),
                        1,
                        5,
                        10,
                        2,
                        true
                ));

        mockMvc.perform(get("/api/v1/organizations")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalElements").value(10));

        verify(organizationService).findAll(1, 5);
    }

    @Test
    void findAllRejectsNegativePage() throws Exception {

        mockMvc.perform(get("/api/v1/organizations")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findAllRejectsPageSizeAboveMaximum() throws Exception {

        mockMvc.perform(get("/api/v1/organizations")
                        .param("size", "51"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findOpportunitiesByOrganizationReturnsOpportunities() throws Exception {

        OpportunityResponse response = new OpportunityResponse(
                opportunityId,
                "Software Engineering Intern",
                "A test opportunity",
                "Computer Science",
                com.launchpath.opportunity.OpportunityType.INTERNSHIP,
                com.launchpath.opportunity.WorkMode.HYBRID,
                com.launchpath.opportunity.AvailabilityStatus.UNKNOWN,
                com.launchpath.opportunity.ReviewStatus.PENDING,
                "LaunchPath Test Organization",
                "https://example.com/apply",
                LocalDate.of(2027, 6, 1)
        );

        when(opportunityService.findByOrganizationId(organizationId))
                .thenReturn(List.of(response));

        mockMvc.perform(get(
                        "/api/v1/organizations/{organizationId}/opportunities",
                        organizationId
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id")
                        .value(opportunityId.toString()))
                .andExpect(jsonPath("$[0].title")
                        .value("Software Engineering Intern"))
                .andExpect(jsonPath("$[0].organizationName")
                        .value("LaunchPath Test Organization"));

        verify(opportunityService).findByOrganizationId(organizationId);
    }

    @Test
    void findOpportunitiesByOrganizationReturnsEmptyList() throws Exception {

        when(opportunityService.findByOrganizationId(organizationId))
                .thenReturn(List.of());

        mockMvc.perform(get(
                        "/api/v1/organizations/{organizationId}/opportunities",
                        organizationId
                ))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(opportunityService).findByOrganizationId(organizationId);
    }
}
