package com.launchpath.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicListingsAllowAnonymousVisitors() throws Exception {
        mockMvc.perform(get("/api/v1/opportunities"))
                .andExpect(status().isOk());
    }

    @Test
    void anonymousVisitorsCannotCreateOpportunities() throws Exception {
        mockMvc.perform(post("/api/v1/opportunities"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anonymousVisitorsCannotAccessAdminQueue() throws Exception {
        mockMvc.perform(get("/api/v1/admin/opportunities/pending"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminsCanAccessAdminQueue() throws Exception {
        mockMvc.perform(get("/api/v1/admin/opportunities/pending"))
                .andExpect(status().isOk());
    }
}
