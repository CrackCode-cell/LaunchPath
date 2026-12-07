package com.launchpath.organization;

import com.launchpath.organization.dto.CreateOrganizationRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    void findAllReturnsOrganizations() {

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

        when(repository.findAll()).thenReturn(List.of(first, second));

        List<OrganizationResponse> responses = service.findAll();

        assertEquals(2, responses.size());
        assertEquals("Company One", responses.get(0).name());
        assertEquals("Company Two", responses.get(1).name());

        verify(repository).findAll();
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
