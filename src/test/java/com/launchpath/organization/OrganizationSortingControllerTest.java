package com.launchpath.organization;

import org.springframework.security.test.context.support.WithMockUser;
import com.launchpath.common.PageResponse;
import com.launchpath.exception.GlobalExceptionHandler;
import com.launchpath.opportunity.OpportunityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrganizationController.class)
@Import(GlobalExceptionHandler.class)
@WithMockUser(roles = "ADMIN")
class OrganizationSortingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrganizationService organizationService;

    @MockBean
    private OpportunityService opportunityService;

    @Test
    void findAllAcceptsDescendingNameSorting() throws Exception {
        PageResponse<OrganizationResponse> response =
                new PageResponse<>(
                        List.of(),
                        0,
                        10,
                        0,
                        0,
                        true
                );

        when(organizationService.findAll(0, 10, "name", "desc"))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/organizations")
                        .param("sortBy", "name")
                        .param("direction", "desc"))
                .andExpect(status().isOk());

        verify(organizationService).findAll(0, 10, "name", "desc");
    }

    @Test
    void findAllRejectsInvalidSortField() throws Exception {
        mockMvc.perform(get("/api/v1/organizations")
                        .param("sortBy", "website"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findAllRejectsInvalidSortDirection() throws Exception {
        mockMvc.perform(get("/api/v1/organizations")
                        .param("direction", "sideways"))
                .andExpect(status().isBadRequest());
    }
}
