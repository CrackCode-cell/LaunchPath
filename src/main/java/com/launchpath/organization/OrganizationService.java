package com.launchpath.organization;

import com.launchpath.common.PageResponse;
import com.launchpath.organization.dto.CreateOrganizationRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.List;

@Service
public class OrganizationService {

    private final OrganizationRepository repository;

    public OrganizationService(OrganizationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public OrganizationResponse create(CreateOrganizationRequest request) {
        Organization organization = new Organization(
                request.name(),
                request.website(),
                request.description()
        );

        Organization savedOrganization = repository.save(organization);

        return OrganizationResponse.from(savedOrganization);
    }

    @Transactional
    public OrganizationResponse registerOwned(
            String clerkUserId,
            CreateOrganizationRequest request) {

        if (clerkUserId == null || clerkUserId.isBlank()) {
            throw new IllegalArgumentException("Authenticated Clerk identity is required.");
        }

        if (repository.existsByOwnerClerkUserId(clerkUserId)) {
            throw new IllegalStateException(
                    "This account already owns an organization."
            );
        }

        Organization organization = new Organization(
                request.name(),
                request.website(),
                request.description()
        );

        organization.assignOwner(clerkUserId);

        return OrganizationResponse.from(repository.save(organization));
    }

    @Transactional(readOnly = true)
    public OrganizationResponse findOwned(String clerkUserId) {
        Organization organization = repository
                .findByOwnerClerkUserId(clerkUserId)
                .orElseThrow(() -> new OrganizationNotFoundException(
                        new UUID(0L, 0L)
                ));

        return OrganizationResponse.from(organization);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrganizationResponse> findAll(int page, int size) {
        return findAll(page, size, "name", "asc");
    }

    @Transactional(readOnly = true)
    public PageResponse<OrganizationResponse> findAll(
            int page,
            int size,
            String sortBy,
            String direction) {

        if (!"name".equals(sortBy)) {
            throw new IllegalArgumentException(
                    "sortBy must be name"
            );
        }

        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        var organizations = repository.findAll(
                        PageRequest.of(
                                page,
                                size,
                                Sort.by(sortDirection, sortBy)
                        )
                )
                .map(OrganizationResponse::from);

        return PageResponse.from(organizations);
    }

    @Transactional(readOnly = true)
    public OrganizationResponse findById(UUID id) {
        Organization organization = repository.findById(id)
                .orElseThrow(() ->
                        new OrganizationNotFoundException(id)
                );

        return OrganizationResponse.from(organization);
    }

    @Transactional(readOnly = true)
    public List<OrganizationModerationResponse> findPendingOrganizations() {
        return repository.findByVerificationStatusOrderByNameAsc(
                        OrganizationStatus.PENDING)
                .stream()
                .map(OrganizationModerationResponse::from)
                .toList();
    }

    @Transactional
    public OrganizationModerationResponse approveOrganization(UUID id) {
        Organization organization = repository.findById(id)
                .orElseThrow(() -> new OrganizationNotFoundException(id));

        if (organization.getVerificationStatus() != OrganizationStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending organizations can be approved.");
        }

        organization.approve();
        return OrganizationModerationResponse.from(repository.save(organization));
    }

    @Transactional
    public OrganizationModerationResponse rejectOrganization(UUID id) {
        Organization organization = repository.findById(id)
                .orElseThrow(() -> new OrganizationNotFoundException(id));

        if (organization.getVerificationStatus() != OrganizationStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending organizations can be rejected.");
        }

        organization.reject();
        return OrganizationModerationResponse.from(repository.save(organization));
    }

}
