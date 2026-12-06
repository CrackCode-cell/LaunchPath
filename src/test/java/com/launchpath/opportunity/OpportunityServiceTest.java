package com.launchpath.opportunity;

import com.launchpath.common.PageResponse;
import com.launchpath.opportunity.dto.CreateOpportunityRequest;
import com.launchpath.opportunity.dto.UpdateOpportunityRequest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class OpportunityServiceTest {

    @Mock
    private OpportunityRepository repository;

    @InjectMocks
    private OpportunityService service;

    @Test
    void findByIdReturnsOpportunityWhenItExists() {

        UUID opportunityId = UUID.randomUUID();

        Opportunity opportunity = org.mockito.Mockito.mock(Opportunity.class);

        when(opportunity.getId()).thenReturn(opportunityId);
        when(opportunity.getTitle()).thenReturn("Software Engineering Intern");

        when(repository.findById(opportunityId))
                .thenReturn(Optional.of(opportunity));

        OpportunityResponse response = service.findById(opportunityId);

        assertEquals(opportunityId, response.id());
        assertEquals("Software Engineering Intern", response.title());
    }

    @Test
    void findByIdThrowsExceptionWhenOpportunityDoesNotExist() {

        UUID opportunityId = UUID.randomUUID();

        when(repository.findById(opportunityId))
                .thenReturn(Optional.empty());

        assertThrows(
                OpportunityNotFoundException.class,
                () -> service.findById(opportunityId)
        );
    }

    @Test
    void createSavesOpportunitySuccessfully() {

        CreateOpportunityRequest request = new CreateOpportunityRequest(
                "Software Engineering Intern",
                "Work on backend projects.",
                "Computer Science",
                OpportunityType.INTERNSHIP,
                WorkMode.HYBRID,
                "LaunchPath Test Company",
                "https://example.com/internship",
                LocalDate.of(2027, 3, 15)
        );

        UUID opportunityId = UUID.randomUUID();

        Opportunity savedOpportunity =
                org.mockito.Mockito.mock(Opportunity.class);

        when(savedOpportunity.getId()).thenReturn(opportunityId);
        when(savedOpportunity.getTitle())
                .thenReturn("Software Engineering Intern");
        when(savedOpportunity.getOrganizationName())
                .thenReturn("LaunchPath Test Company");

        when(repository.save(any(Opportunity.class)))
                .thenReturn(savedOpportunity);

        OpportunityResponse response = service.create(request);

        assertEquals(opportunityId, response.id());
        assertEquals("Software Engineering Intern", response.title());
        assertEquals("LaunchPath Test Company", response.organizationName());

        verify(repository).save(any(Opportunity.class));
    }

    @Test
    void updateModifiesExistingOpportunity() {

        UUID opportunityId = UUID.randomUUID();

        Opportunity existingOpportunity = new Opportunity(
                "Old Internship Title",
                "Old description",
                "Computer Science",
                OpportunityType.INTERNSHIP,
                WorkMode.REMOTE,
                "Old Company",
                "https://example.com/old",
                LocalDate.of(2027, 2, 1)
        );

        UpdateOpportunityRequest request = new UpdateOpportunityRequest(
                "Updated Internship Title",
                "Updated description",
                "Software Engineering",
                OpportunityType.INTERNSHIP,
                WorkMode.HYBRID,
                "New Company",
                "https://example.com/new",
                LocalDate.of(2027, 4, 1)
        );

        when(repository.findById(opportunityId))
                .thenReturn(Optional.of(existingOpportunity));

        OpportunityResponse response =
                service.update(opportunityId, request);

        assertEquals("Updated Internship Title", response.title());
        assertEquals("New Company", response.organizationName());
        assertEquals("Updated description", response.description());
        assertEquals(WorkMode.HYBRID, response.workMode());

        verify(repository).findById(opportunityId);
        verify(repository, never()).save(any(Opportunity.class));
    }

    @Test
    void deleteRemovesExistingOpportunity() {

        UUID opportunityId = UUID.randomUUID();

        Opportunity opportunity = new Opportunity(
                "Software Engineering Intern",
                "Backend development opportunity.",
                "Computer Science",
                OpportunityType.INTERNSHIP,
                WorkMode.REMOTE,
                "Test Company",
                "https://example.com",
                LocalDate.of(2027, 3, 15)
        );

        when(repository.findById(opportunityId))
                .thenReturn(Optional.of(opportunity));

        service.delete(opportunityId);

        verify(repository).findById(opportunityId);
        verify(repository).delete(opportunity);
    }

    @Test
    void deleteThrowsExceptionWhenOpportunityDoesNotExist() {

        UUID opportunityId = UUID.randomUUID();

        when(repository.findById(opportunityId))
                .thenReturn(Optional.empty());

        assertThrows(
                OpportunityNotFoundException.class,
                () -> service.delete(opportunityId)
        );
    }

    @Test
    void findAllReturnsPaginatedOpportunities() {

        Opportunity first = org.mockito.Mockito.mock(Opportunity.class);
        Opportunity second = org.mockito.Mockito.mock(Opportunity.class);

        when(first.getTitle()).thenReturn("Backend Intern");
        when(second.getTitle()).thenReturn("Software Intern");

        Page<Opportunity> opportunityPage = new PageImpl<>(
                List.of(first, second)
        );

        when(repository.findAll(any(PageRequest.class)))
                .thenReturn(opportunityPage);

        PageResponse<OpportunityResponse> response =
                service.findAll(0, 2);

        assertEquals(2, response.totalElements());
        assertEquals(1, response.totalPages());
        assertEquals(0, response.page());
        assertEquals(2, response.size());
        assertEquals(true, response.last());

        assertEquals("Backend Intern", response.content().get(0).title());
        assertEquals("Software Intern", response.content().get(1).title());

        verify(repository).findAll(
                PageRequest.of(0, 2, Sort.by("title").ascending())
        );
    }
}
