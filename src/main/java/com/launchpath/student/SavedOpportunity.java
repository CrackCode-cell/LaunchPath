package com.launchpath.student;

import com.launchpath.opportunity.Opportunity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "saved_opportunities",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_saved_opportunity_student",
        columnNames = {"clerk_user_id", "opportunity_id"}
    )
)
public class SavedOpportunity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "clerk_user_id", nullable = false)
    private String clerkUserId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opportunity_id", nullable = false)
    private Opportunity opportunity;

    @Column(name = "saved_at", nullable = false)
    private LocalDateTime savedAt;

    protected SavedOpportunity() {
    }

    public SavedOpportunity(String clerkUserId, Opportunity opportunity) {
        this.clerkUserId = clerkUserId;
        this.opportunity = opportunity;
        this.savedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public String getClerkUserId() {
        return clerkUserId;
    }

    public Opportunity getOpportunity() {
        return opportunity;
    }

    public LocalDateTime getSavedAt() {
        return savedAt;
    }
}
