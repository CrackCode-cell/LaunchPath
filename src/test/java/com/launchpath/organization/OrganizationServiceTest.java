package com.launchpath.organization;

import com.launchpath.common.PageResponse;
import com.launchpath.organization.dto.CreateOrganizationRequest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrganizationServiceTest {

    @Mock
    private OrganizationRepository repository;

    @InjectMocks
    private OrganizationService service;

    @Test
    void createSavesOrganizationSuccessfully() {
        CreateOrganizationRequest request =
                new CreateOrganizationRequest(
                        "LaunchPath Test Company",
                        "https://example.com",
                        "A test organization"
                );

        when(repository.save(any(Organization.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrganizationResponse response = service.create(request);

        assertEquals("LaunchPath Test Company", response.name());
        assertEquals("https://example.com", response.website());
        assertEquals("A test organization", response.description());

        verify(repository).save(any(Organization.class));
    }

    @Test
    void findAllReturnsPaginatedOrganizations() {
        Organization first = new Organization(
                "Company One",
                "https://one.com",
                "First organization"
        );

        Organization second = new Organization(
                "Company Two",
                "https://two.com",
                "Second organization"
        );

        Page<Organization> organizationPage = new PageImpl<>(
                List.of(first, second),
                PageRequest.of(0, 10),
                2
        );

        when(repository.findAll(any(PageRequest.class)))
                .thenReturn(organizationPage);

        PageResponse<OrganizationResponse> response =
                service.findAll(0, 10);

        assertEquals(2, response.content().size());
        assertEquals("Company One", response.content().get(0).name());
        assertEquals("Company Two", response.content().get(1).name());
        assertEquals(0, response.page());
        assertEquals(10, response.size());
        assertEquals(2, response.totalElements());
        assertEquals(1, response.totalPages());
        assertTrue(response.last());

        verify(repository).findAll(any(PageRequest.class));
    }

    @Test
    void findByIdReturnsOrganization() {
        UUID id = UUID.randomUUID();
        Organization organization = mock(Organization.class);

        when(repository.findById(id)).thenReturn(Optional.of(organization));
        when(organization.getName()).thenReturn("LaunchPath Test Company");
        when(organization.getWebsite()).thenReturn("https://example.com");
        when(organization.getDescription()).thenReturn("A test organization");
        when(organization.getId()).thenReturn(id);

        OrganizationResponse response = service.findById(id);

        assertEquals(id, response.id());
        assertEquals("LaunchPath Test Company", response.name());

        verify(repository).findById(id);
    }

    @Test
    void findByIdThrowsWhenOrganizationDoesNotExist() {
        UUID id = UUID.randomUUID();

        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                OrganizationNotFoundException.class,
                () -> service.findById(id)
        );

        verify(repository).findById(id);
    }
}
