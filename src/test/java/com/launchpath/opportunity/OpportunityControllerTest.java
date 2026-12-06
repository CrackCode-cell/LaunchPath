package com.launchpath.opportunity;

import com.launchpath.common.PageResponse;
import com.launchpath.exception.GlobalExceptionHandler;
import com.launchpath.opportunity.dto.CreateOpportunityRequest;
import com.launchpath.opportunity.dto.UpdateOpportunityRequest;

import org.junit.jupiter.api.Test;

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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OpportunityController.class)
@Import(GlobalExceptionHandler.class)
class OpportunityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OpportunityService service;

    private final UUID opportunityId =
            UUID.fromString("783d78ee-50b9-4b38-b938-fc66360eaa07");

    private OpportunityResponse sampleResponse() {
        return new OpportunityResponse(
                opportunityId,
                "Software Engineering Intern",
                "Work on backend software development projects.",
                "Computer Science",
                OpportunityType.INTERNSHIP,
                WorkMode.HYBRID,
                AvailabilityStatus.UNKNOWN,
                "LaunchPath Test Company",
                "https://example.com/internship",
                LocalDate.of(2027, 3, 15)
        );
    }

    @Test
    void findAllReturnsOpportunities() throws Exception {

        var response = sampleResponse();

        var pageResponse = new PageResponse<>(
                List.of(response),
                0,
                10,
                1,
                1,
                true
        );

        when(service.findAll(0, 10)).thenReturn(pageResponse);

        mockMvc.perform(get("/api/v1/opportunities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title")
                        .value("Software Engineering Intern"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.last").value(true));

        verify(service).findAll(0, 10);
    }

    @Test
    void findByIdReturnsOpportunity() throws Exception {

        when(service.findById(opportunityId))
                .thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/opportunities/" + opportunityId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Software Engineering Intern"))
                .andExpect(jsonPath("$.organizationName")
                        .value("LaunchPath Test Company"));
    }

    @Test
    void findByIdReturns404WhenOpportunityDoesNotExist()
            throws Exception {

        when(service.findById(opportunityId))
                .thenThrow(new OpportunityNotFoundException(opportunityId));

        mockMvc.perform(get("/api/v1/opportunities/" + opportunityId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void createReturns201WhenOpportunityIsCreated()
            throws Exception {

        when(service.create(any(CreateOpportunityRequest.class)))
                .thenReturn(sampleResponse());

        String requestBody = """
                {
                    "title": "Software Engineering Intern",
                    "description": "Work on backend software development projects.",
                    "field": "Computer Science",
                    "opportunityType": "INTERNSHIP",
                    "workMode": "HYBRID",
                    "organizationName": "LaunchPath Test Company",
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
                org.mockito.ArgumentMatchers.eq(opportunityId),
                any(UpdateOpportunityRequest.class)
        )).thenReturn(sampleResponse());

        String requestBody = """
                {
                    "title": "Updated Software Engineering Intern",
                    "description": "Updated description.",
                    "field": "Computer Science",
                    "opportunityType": "INTERNSHIP",
                    "workMode": "REMOTE",
                    "organizationName": "LaunchPath Test Company",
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
    void deleteReturns204WhenOpportunityIsDeleted()
            throws Exception {

        mockMvc.perform(delete(
                        "/api/v1/opportunities/" + opportunityId))
                .andExpect(status().isNoContent());

        verify(service).delete(opportunityId);
    }

    @Test
    void createReturns400WhenRequestValidationFails()
            throws Exception {

        String invalidRequest = """
                {
                    "title": "",
                    "description": "Invalid opportunity.",
                    "field": "Computer Science",
                    "opportunityType": "INTERNSHIP",
                    "workMode": "HYBRID",
                    "organizationName": "LaunchPath Test Company",
                    "applicationUrl": "https://example.com",
                    "deadline": "2027-03-15"
                }
                """;

        mockMvc.perform(post("/api/v1/opportunities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Request validation failed"))
                .andExpect(jsonPath("$.validationErrors.title").exists());
    }

    @Test
    void findAllReturns400WhenPageIsNegative() throws Exception {

        mockMvc.perform(get("/api/v1/opportunities")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findAllReturns400WhenPageSizeExceedsMaximum()
            throws Exception {

        mockMvc.perform(get("/api/v1/opportunities")
                        .param("size", "100"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findByIdReturns400WhenUuidIsInvalid() throws Exception {

        mockMvc.perform(get("/api/v1/opportunities/not-a-valid-uuid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createReturns400WhenRequestBodyIsMissing()
            throws Exception {

        mockMvc.perform(post("/api/v1/opportunities")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void createReturns400WhenOpportunityTypeIsInvalid()
            throws Exception {

        String invalidRequest = """
                {
                    "title": "Software Engineering Intern",
                    "description": "Backend development.",
                    "field": "Computer Science",
                    "opportunityType": "INVALID_TYPE",
                    "workMode": "HYBRID",
                    "organizationName": "LaunchPath Test Company",
                    "applicationUrl": "https://example.com",
                    "deadline": "2027-03-15"
                }
                """;

        mockMvc.perform(post("/api/v1/opportunities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
