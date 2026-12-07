package com.launchpath.organization;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "organizations")
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(length = 500)
    private String website;

    @Column(length = 2000)
    private String description;

    protected Organization() {
    }

    public Organization(String name, String website, String description) {
        this.name = name;
        this.website = website;
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getWebsite() {
        return website;
    }

    public String getDescription() {
        return description;
    }

}
