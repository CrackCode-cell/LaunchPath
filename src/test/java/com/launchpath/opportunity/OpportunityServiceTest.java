package com.launchpath.opportunity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OpportunityServiceTest {

    @Mock
    private OpportunityRepository repository;

    @InjectMocks
    private OpportunityService service;

    @Test
    void findByIdReturnsOpportunityWhenItExists() {

        // Arrange
        UUID opportunityId = UUID.randomUUID();

        Opportunity opportunity = org.mockito.Mockito.mock(Opportunity.class);

        when(opportunity.getId()).thenReturn(opportunityId);
        when(opportunity.getTitle()).thenReturn("Software Engineering Intern");

        when(repository.findById(opportunityId))
                .thenReturn(Optional.of(opportunity));

        // Act
        OpportunityResponse response = service.findById(opportunityId);

        // Assert
        assertEquals(opportunityId, response.id());
        assertEquals("Software Engineering Intern", response.title());
    }

    @Test
    void findByIdThrowsExceptionWhenOpportunityDoesNotExist() {

        // Arrange
        UUID opportunityId = UUID.randomUUID();

        when(repository.findById(opportunityId))
                .thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(
                OpportunityNotFoundException.class,
                () -> service.findById(opportunityId)
        );
    }
}
