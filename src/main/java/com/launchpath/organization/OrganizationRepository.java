package com.launchpath.organization;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

public interface OrganizationRepository
        extends JpaRepository<Organization, UUID> {

    Optional<Organization> findByOwnerClerkUserId(String ownerClerkUserId);

    boolean existsByOwnerClerkUserId(String ownerClerkUserId);

    List<Organization> findByVerificationStatusOrderByNameAsc(
            OrganizationStatus verificationStatus);

}
