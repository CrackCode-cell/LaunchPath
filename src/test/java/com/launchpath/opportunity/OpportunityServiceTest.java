package com.launchpath.opportunity;

import com.launchpath.common.PageResponse;
import com.launchpath.opportunity.dto.CreateOpportunityRequest;
import com.launchpath.opportunity.dto.UpdateOpportunityRequest;
import com.launchpath.organization.Organization;
import com.launchpath.organization.OrganizationRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class OpportunityServiceTest {

    @Mock
    private OpportunityRepository repository;

    @Mock
    private OrganizationRepository organizationRepository;

    @InjectMocks
    private OpportunityService service;

    @Test
    void findByIdReturnsApprovedOpportunityWhenItExists() {
        UUID opportunityId = UUID.randomUUID();
        Opportunity opportunity = org.mockito.Mockito.mock(Opportunity.class);

        when(opportunity.getId()).thenReturn(opportunityId);
        when(opportunity.getTitle()).thenReturn("Software Engineering Intern");

        when(repository.findByIdAndReviewStatus(
                opportunityId,
                ReviewStatus.APPROVED
        )).thenReturn(Optional.of(opportunity));

        OpportunityResponse response = service.findById(opportunityId);

        assertEquals(opportunityId, response.id());
        assertEquals("Software Engineering Intern", response.title());
    }

    @Test
    void findByIdThrowsExceptionWhenApprovedOpportunityDoesNotExist() {
        UUID opportunityId = UUID.randomUUID();

        when(repository.findByIdAndReviewStatus(
                opportunityId,
                ReviewStatus.APPROVED
        )).thenReturn(Optional.empty());

        assertThrows(
                OpportunityNotFoundException.class,
                () -> service.findById(opportunityId)
        );
    }

    @Test
    void createSavesOpportunitySuccessfully() {
        UUID organizationId = UUID.randomUUID();

        Organization organization = new Organization(
                "LaunchPath Test Company",
                "https://example.com",
                "Test organization"
        );

        when(organizationRepository.findById(organizationId))
                .thenReturn(Optional.of(organization));

        CreateOpportunityRequest request = new CreateOpportunityRequest(
                "Software Engineering Intern",
                "Work on backend projects.",
                "Computer Science",
                OpportunityType.INTERNSHIP,
                WorkMode.HYBRID,
                organizationId,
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

        verify(organizationRepository).findById(organizationId);
        verify(repository).save(any(Opportunity.class));
    }

    @Test
    void updateModifiesExistingOpportunity() {
        UUID opportunityId = UUID.randomUUID();
        UUID organizationId = UUID.randomUUID();

        Organization organization = new Organization(
                "New Company",
                "https://example.com",
                "Updated test organization"
        );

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
                organizationId,
                "https://example.com/new",
                LocalDate.of(2027, 4, 1)
        );

        when(repository.findById(opportunityId))
                .thenReturn(Optional.of(existingOpportunity));

        when(organizationRepository.findById(organizationId))
                .thenReturn(Optional.of(organization));

        OpportunityResponse response =
                service.update(opportunityId, request);

        assertEquals("Updated Internship Title", response.title());
        assertEquals("New Company", response.organizationName());
        assertEquals("Updated description", response.description());
        assertEquals(WorkMode.HYBRID, response.workMode());

        verify(repository).findById(opportunityId);
        verify(organizationRepository).findById(organizationId);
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
    void findAllReturnsApprovedOpportunitiesWhenNoFiltersAreSpecified() {
        Opportunity first = org.mockito.Mockito.mock(Opportunity.class);
        Opportunity second = org.mockito.Mockito.mock(Opportunity.class);

        when(first.getTitle()).thenReturn("Backend Intern");
        when(second.getTitle()).thenReturn("Software Intern");

        Page<Opportunity> opportunityPage = new PageImpl<>(
                List.of(first, second)
        );

        when(repository.findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(null),
                eq(null),
                eq(null),
                any(Pageable.class)
        )).thenReturn(opportunityPage);

        PageResponse<OpportunityResponse> response =
                service.findAll(0, 2, null, null, null);

        assertEquals(2, response.totalElements());
        assertEquals(1, response.totalPages());
        assertEquals(0, response.page());
        assertEquals(2, response.size());
        assertEquals(true, response.last());
        assertEquals("Backend Intern", response.content().get(0).title());
        assertEquals("Software Intern", response.content().get(1).title());

        verify(repository).findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(null),
                eq(null),
                eq(null),
                eq(PageRequest.of(0, 2, Sort.by("title").ascending()))
        );

        verify(repository, never()).findAll(any(Pageable.class));
    }

    @Test
    void findAllFiltersByOpportunityType() {
        Opportunity opportunity = org.mockito.Mockito.mock(Opportunity.class);
        when(opportunity.getTitle()).thenReturn("Software Engineering Intern");

        Page<Opportunity> matchingPage =
                new PageImpl<>(List.of(opportunity));

        when(repository.findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(OpportunityType.INTERNSHIP),
                eq(null),
                eq(null),
                any(Pageable.class)
        )).thenReturn(matchingPage);

        PageResponse<OpportunityResponse> response = service.findAll(
                0, 10, OpportunityType.INTERNSHIP, null, null
        );

        assertEquals(1, response.totalElements());
        assertEquals(
                "Software Engineering Intern",
                response.content().get(0).title()
        );

        verify(repository).findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(OpportunityType.INTERNSHIP),
                eq(null),
                eq(null),
                eq(PageRequest.of(0, 10, Sort.by("title").ascending()))
        );
    }

    @Test
    void findAllFiltersByWorkMode() {
        Opportunity opportunity = org.mockito.Mockito.mock(Opportunity.class);
        when(opportunity.getTitle()).thenReturn("Remote Software Intern");

        Page<Opportunity> matchingPage =
                new PageImpl<>(List.of(opportunity));

        when(repository.findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(null),
                eq(WorkMode.REMOTE),
                eq(null),
                any(Pageable.class)
        )).thenReturn(matchingPage);

        PageResponse<OpportunityResponse> response = service.findAll(
                0, 10, null, WorkMode.REMOTE, null
        );

        assertEquals(1, response.totalElements());
        assertEquals(
                "Remote Software Intern",
                response.content().get(0).title()
        );

        verify(repository).findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(null),
                eq(WorkMode.REMOTE),
                eq(null),
                eq(PageRequest.of(0, 10, Sort.by("title").ascending()))
        );
    }

    @Test
    void findAllFiltersByAvailabilityStatus() {
        Opportunity opportunity = org.mockito.Mockito.mock(Opportunity.class);

        when(opportunity.getTitle()).thenReturn("Open Research Opportunity");
        when(opportunity.getAvailabilityStatus())
                .thenReturn(AvailabilityStatus.OPEN);

        Page<Opportunity> matchingPage =
                new PageImpl<>(List.of(opportunity));

        when(repository.findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(null),
                eq(null),
                eq(AvailabilityStatus.OPEN),
                any(Pageable.class)
        )).thenReturn(matchingPage);

        PageResponse<OpportunityResponse> response = service.findAll(
                0, 10, null, null, AvailabilityStatus.OPEN
        );

        assertEquals(1, response.totalElements());
        assertEquals(
                "Open Research Opportunity",
                response.content().get(0).title()
        );
        assertEquals(
                AvailabilityStatus.OPEN,
                response.content().get(0).availabilityStatus()
        );

        verify(repository).findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(null),
                eq(null),
                eq(AvailabilityStatus.OPEN),
                eq(PageRequest.of(0, 10, Sort.by("title").ascending()))
        );
    }

    @Test
    void findAllFiltersByOpportunityTypeAndWorkMode() {
        Opportunity opportunity = org.mockito.Mockito.mock(Opportunity.class);
        when(opportunity.getTitle()).thenReturn("Hybrid Software Intern");

        Page<Opportunity> matchingPage =
                new PageImpl<>(List.of(opportunity));

        when(repository.findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(OpportunityType.INTERNSHIP),
                eq(WorkMode.HYBRID),
                eq(null),
                any(Pageable.class)
        )).thenReturn(matchingPage);

        PageResponse<OpportunityResponse> response = service.findAll(
                0, 10, OpportunityType.INTERNSHIP, WorkMode.HYBRID, null
        );

        assertEquals(1, response.totalElements());
        assertEquals("Hybrid Software Intern", response.content().get(0).title());

        verify(repository).findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(OpportunityType.INTERNSHIP),
                eq(WorkMode.HYBRID),
                eq(null),
                any(Pageable.class)
        );
    }

    @Test
    void findAllFiltersByOpportunityTypeAndAvailabilityStatus() {
        Opportunity opportunity = org.mockito.Mockito.mock(Opportunity.class);
        when(opportunity.getTitle()).thenReturn("Open Internship");

        Page<Opportunity> matchingPage =
                new PageImpl<>(List.of(opportunity));

        when(repository.findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(OpportunityType.INTERNSHIP),
                eq(null),
                eq(AvailabilityStatus.OPEN),
                any(Pageable.class)
        )).thenReturn(matchingPage);

        PageResponse<OpportunityResponse> response = service.findAll(
                0, 10, OpportunityType.INTERNSHIP, null, AvailabilityStatus.OPEN
        );

        assertEquals(1, response.totalElements());
        assertEquals("Open Internship", response.content().get(0).title());

        verify(repository).findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(OpportunityType.INTERNSHIP),
                eq(null),
                eq(AvailabilityStatus.OPEN),
                any(Pageable.class)
        );
    }

    @Test
    void findAllFiltersByWorkModeAndAvailabilityStatus() {
        Opportunity opportunity = org.mockito.Mockito.mock(Opportunity.class);
        when(opportunity.getTitle()).thenReturn("Remote Open Research");

        Page<Opportunity> matchingPage =
                new PageImpl<>(List.of(opportunity));

        when(repository.findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(null),
                eq(WorkMode.REMOTE),
                eq(AvailabilityStatus.OPEN),
                any(Pageable.class)
        )).thenReturn(matchingPage);

        PageResponse<OpportunityResponse> response = service.findAll(
                0, 10, null, WorkMode.REMOTE, AvailabilityStatus.OPEN
        );

        assertEquals(1, response.totalElements());
        assertEquals("Remote Open Research", response.content().get(0).title());

        verify(repository).findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(null),
                eq(WorkMode.REMOTE),
                eq(AvailabilityStatus.OPEN),
                any(Pageable.class)
        );
    }

    @Test
    void findAllFiltersByAllThreeCriteria() {
        Opportunity opportunity = org.mockito.Mockito.mock(Opportunity.class);
        when(opportunity.getTitle()).thenReturn("Hybrid Internship");

        Page<Opportunity> matchingPage =
                new PageImpl<>(List.of(opportunity));

        when(repository.findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(OpportunityType.INTERNSHIP),
                eq(WorkMode.HYBRID),
                eq(AvailabilityStatus.UNKNOWN),
                any(Pageable.class)
        )).thenReturn(matchingPage);

        PageResponse<OpportunityResponse> response = service.findAll(
                0,
                10,
                OpportunityType.INTERNSHIP,
                WorkMode.HYBRID,
                AvailabilityStatus.UNKNOWN
        );

        assertEquals(1, response.totalElements());
        assertEquals("Hybrid Internship", response.content().get(0).title());

        verify(repository).findByFiltersAndReviewStatus(
                eq(ReviewStatus.APPROVED),
                eq(OpportunityType.INTERNSHIP),
                eq(WorkMode.HYBRID),
                eq(AvailabilityStatus.UNKNOWN),
                any(Pageable.class)
        );
    }
}
