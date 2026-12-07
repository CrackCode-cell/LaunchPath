package com.launchpath.organization;

import com.launchpath.common.PageResponse;
import com.launchpath.organization.dto.CreateOrganizationRequest;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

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

    @Transactional(readOnly = true)
    public PageResponse<OrganizationResponse> findAll(int page, int size) {

        var organizations = repository.findAll(PageRequest.of(page, size))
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
}
