package com.launchpath.opportunity;

import com.launchpath.config.SecurityConfig;
import com.launchpath.common.PageResponse;
import com.launchpath.exception.GlobalExceptionHandler;
import com.launchpath.opportunity.dto.CreateOpportunityRequest;
import com.launchpath.opportunity.dto.UpdateOpportunityRequest;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OpportunityController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
@WithMockUser(roles = "ADMIN")
class OpportunityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OpportunityService service;

    private final UUID opportunityId =
            UUID.fromString("783d78ee-50b9-4b38-b938-fc66360eaa07");

    private final UUID organizationId =
            UUID.fromString("123d78ee-50b9-4b38-b938-fc66360eaa07");

    private OpportunityResponse sampleResponse() {
        return new OpportunityResponse(
                opportunityId,
                "Software Engineering Intern",
                "Work on backend software development projects.",
                "Computer Science",
                OpportunityType.INTERNSHIP,
                WorkMode.HYBRID,
                AvailabilityStatus.UNKNOWN,
                ReviewStatus.PENDING,
                "LaunchPath Test Company",
                "https://example.com/internship",
                LocalDate.of(2027, 3, 15)
        );
    }

    @Test
    void findAllReturnsOpportunities() throws Exception {
        OpportunityResponse response = sampleResponse();

        PageResponse<OpportunityResponse> pageResponse =
                new PageResponse<>(
                        List.of(response),
                        0,
                        10,
                        1,
                        1,
                        true
                );

        when(service.findAll(0, 10, null, null, null))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/api/v1/opportunities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title")
                        .value("Software Engineering Intern"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.last").value(true));

        verify(service).findAll(0, 10, null, null, null);
    }

    @Test
    void findAllFiltersByOpportunityType() throws Exception {
        OpportunityResponse response = sampleResponse();

        PageResponse<OpportunityResponse> pageResponse =
                new PageResponse<>(
                        List.of(response),
                        0,
                        10,
                        1,
                        1,
                        true
                );

        when(service.findAll(
                0, 10, OpportunityType.INTERNSHIP, null, null
        )).thenReturn(pageResponse);

        mockMvc.perform(get("/api/v1/opportunities")
                        .param("opportunityType", "INTERNSHIP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].opportunityType")
                        .value("INTERNSHIP"));

        verify(service).findAll(
                0, 10, OpportunityType.INTERNSHIP, null, null
        );
    }

    @Test
    void findAllFiltersByWorkMode() throws Exception {
        OpportunityResponse response = sampleResponse();

        PageResponse<OpportunityResponse> pageResponse =
                new PageResponse<>(
                        List.of(response),
                        0,
                        10,
                        1,
                        1,
                        true
                );

        when(service.findAll(
                0, 10, null, WorkMode.REMOTE, null
        )).thenReturn(pageResponse);

        mockMvc.perform(get("/api/v1/opportunities")
                        .param("workMode", "REMOTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title")
                        .value("Software Engineering Intern"));

        verify(service).findAll(
                0, 10, null, WorkMode.REMOTE, null
        );
    }

    @Test
    void findAllFiltersByAvailabilityStatus() throws Exception {
        OpportunityResponse response = new OpportunityResponse(
                opportunityId,
                "Open Research Opportunity",
                "Research opportunity description.",
                "Computer Science",
                OpportunityType.RESEARCH,
                WorkMode.REMOTE,
                AvailabilityStatus.OPEN,
                ReviewStatus.PENDING,
                "LaunchPath Test Company",
                "https://example.com/research",
                LocalDate.of(2027, 3, 15)
        );

        PageResponse<OpportunityResponse> pageResponse =
                new PageResponse<>(
                        List.of(response),
                        0,
                        10,
                        1,
                        1,
                        true
                );

        when(service.findAll(
                0, 10, null, null, AvailabilityStatus.OPEN
        )).thenReturn(pageResponse);

        mockMvc.perform(get("/api/v1/opportunities")
                        .param("availabilityStatus", "OPEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].availabilityStatus")
                        .value("OPEN"));

        verify(service).findAll(
                0, 10, null, null, AvailabilityStatus.OPEN
        );
    }

    @Test
    void findByIdReturnsOpportunity() throws Exception {
        when(service.findById(opportunityId))
                .thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/opportunities/" + opportunityId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Software Engineering Intern"));
    }

    @Test
    void findByIdReturnsNotFoundWhenOpportunityDoesNotExist()
            throws Exception {

        when(service.findById(opportunityId))
                .thenThrow(new OpportunityNotFoundException(opportunityId));

        mockMvc.perform(get("/api/v1/opportunities/" + opportunityId))
                .andExpect(status().isNotFound());
    }

    @Test
    void createReturnsCreatedOpportunity() throws Exception {
        when(service.create(any(CreateOpportunityRequest.class)))
                .thenReturn(sampleResponse());

        String requestBody = """
                {
                    "title": "Software Engineering Intern",
                    "description": "Work on backend software development projects.",
                    "field": "Computer Science",
                    "opportunityType": "INTERNSHIP",
                    "workMode": "HYBRID",
                    "organizationId": "123d78ee-50b9-4b38-b938-fc66360eaa07",
                    "applicationUrl": "https://example.com/internship",
                    "deadline": "2027-03-15"
                }
                """;

        mockMvc.perform(post("/api/v1/opportunities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title")
                        .value("Software Engineering Intern"));
    }

    @Test
    void updateReturnsUpdatedOpportunity() throws Exception {
        when(service.update(
                eq(opportunityId),
                any(UpdateOpportunityRequest.class)
        )).thenReturn(sampleResponse());

        String requestBody = """
                {
                    "title": "Software Engineering Intern",
                    "description": "Updated backend software development projects.",
                    "field": "Computer Science",
                    "opportunityType": "INTERNSHIP",
                    "workMode": "HYBRID",
                    "organizationId": "123d78ee-50b9-4b38-b938-fc66360eaa07",
                    "applicationUrl": "https://example.com/internship",
                    "deadline": "2027-03-15"
                }
                """;

        mockMvc.perform(put("/api/v1/opportunities/" + opportunityId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Software Engineering Intern"));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/opportunities/" + opportunityId))
                .andExpect(status().isNoContent());

        verify(service).delete(opportunityId);
    }

    @Test
    void createRejectsInvalidTitle() throws Exception {
        String requestBody = """
                {
                    "title": "",
                    "description": "Description",
                    "field": "Computer Science",
                    "opportunityType": "INTERNSHIP",
                    "workMode": "HYBRID",
                    "organizationId": "123d78ee-50b9-4b38-b938-fc66360eaa07",
                    "applicationUrl": "https://example.com",
                    "deadline": "2027-03-15"
                }
                """;

        mockMvc.perform(post("/api/v1/opportunities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findAllRejectsNegativePage() throws Exception {
        mockMvc.perform(get("/api/v1/opportunities")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findAllRejectsPageSizeAboveMaximum() throws Exception {
        mockMvc.perform(get("/api/v1/opportunities")
                        .param("size", "51"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findByIdRejectsInvalidUuid() throws Exception {
        mockMvc.perform(get("/api/v1/opportunities/not-a-uuid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createRejectsMissingRequestBody() throws Exception {
        mockMvc.perform(post("/api/v1/opportunities")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findAllRejectsInvalidOpportunityType() throws Exception {
        mockMvc.perform(get("/api/v1/opportunities")
                        .param("opportunityType", "INVALID"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findAllFiltersByAllThreeCriteria() throws Exception {
        OpportunityResponse response = sampleResponse();

        PageResponse<OpportunityResponse> pageResponse =
                new PageResponse<>(
                        List.of(response),
                        0,
                        10,
                        1,
                        1,
                        true
                );

        when(service.findAll(
                0,
                10,
                OpportunityType.INTERNSHIP,
                WorkMode.HYBRID,
                AvailabilityStatus.UNKNOWN
        )).thenReturn(pageResponse);

        mockMvc.perform(get("/api/v1/opportunities")
                        .param("opportunityType", "INTERNSHIP")
                        .param("workMode", "HYBRID")
                        .param("availabilityStatus", "UNKNOWN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].opportunityType")
                        .value("INTERNSHIP"))
                .andExpect(jsonPath("$.content[0].workMode")
                        .value("HYBRID"))
                .andExpect(jsonPath("$.content[0].availabilityStatus")
                        .value("UNKNOWN"));

        verify(service).findAll(
                0,
                10,
                OpportunityType.INTERNSHIP,
                WorkMode.HYBRID,
                AvailabilityStatus.UNKNOWN
        );
    }
}
