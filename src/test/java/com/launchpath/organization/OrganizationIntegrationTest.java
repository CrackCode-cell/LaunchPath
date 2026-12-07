package com.launchpath.organization;

import com.launchpath.common.PageResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrganizationIntegrationTest {

    @Autowired
    private OrganizationService service;

    @Autowired
    private OrganizationRepository repository;

    @Test
    void findAllReturnsPaginatedOrganizationsFromDatabase() {

        repository.save(new Organization(
                "Company One",
                "https://one.example.com",
                "First integration test company"
        ));

        repository.save(new Organization(
                "Company Two",
                "https://two.example.com",
                "Second integration test company"
        ));

        repository.save(new Organization(
                "Company Three",
                "https://three.example.com",
                "Third integration test company"
        ));

        PageResponse<OrganizationResponse> firstPage =
                service.findAll(0, 2);

        assertEquals(2, firstPage.content().size());
        assertEquals(0, firstPage.page());
        assertEquals(2, firstPage.size());
        assertEquals(3, firstPage.totalElements());
        assertEquals(2, firstPage.totalPages());
        assertFalse(firstPage.last());

        PageResponse<OrganizationResponse> secondPage =
                service.findAll(1, 2);

        assertEquals(1, secondPage.content().size());
        assertEquals(1, secondPage.page());
        assertEquals(2, secondPage.size());
        assertEquals(3, secondPage.totalElements());
        assertEquals(2, secondPage.totalPages());
        assertTrue(secondPage.last());
    }
}
