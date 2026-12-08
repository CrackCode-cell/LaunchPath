package com.launchpath.opportunity;

import org.springframework.security.test.context.support.WithMockUser;
import com.launchpath.common.PageResponse;
import com.launchpath.exception.GlobalExceptionHandler;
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

@WebMvcTest(OpportunityController.class)
@Import(GlobalExceptionHandler.class)
@WithMockUser(roles = "ADMIN")
class OpportunitySortingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OpportunityService service;

    @Test
    void findAllAcceptsCustomSorting() throws Exception {
        PageResponse<OpportunityResponse> response =
                new PageResponse<>(
                        List.of(),
                        0,
                        10,
                        0,
                        0,
                        true
                );

        when(service.findAll(
                0, 10, null, null, null, "deadline", "desc"
        )).thenReturn(response);

        mockMvc.perform(get("/api/v1/opportunities")
                        .param("sortBy", "deadline")
                        .param("direction", "desc"))
                .andExpect(status().isOk());

        verify(service).findAll(
                0, 10, null, null, null, "deadline", "desc"
        );
    }

    @Test
    void findAllRejectsInvalidSortField() throws Exception {
        mockMvc.perform(get("/api/v1/opportunities")
                        .param("sortBy", "organizationName"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findAllRejectsInvalidSortDirection() throws Exception {
        mockMvc.perform(get("/api/v1/opportunities")
                        .param("direction", "sideways"))
                .andExpect(status().isBadRequest());
    }
}
