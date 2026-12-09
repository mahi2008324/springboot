package com.devconnect.DevConnect.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Project is a JPA entity mapped to the "projects" table.
 *
 * Relationship: every project is owned by exactly one Developer
 * (many projects -> one developer). The foreign key "owner_id" lives on
 * the projects table. The relationship is unidirectional (Developer has no
 * project collection), which keeps the entity graph free of cycles; a
 * developer's projects are looked up through ProjectRepository.
 */
@Entity
@Table(name = "projects",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_project_owner_title",
                columnNames = {"owner_id", "title"}))
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "repository_url")
    private String repositoryUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ProjectStatus status;

    /** Skills / technologies the project uses. Searched by the skill search. */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "project_tech_stack",
            joinColumns = @JoinColumn(name = "project_id"))
    @Column(name = "skill")
    private List<String> techStack = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private Developer owner;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Project() { // Required by JPA
    }

    // ─── Getters and Setters ─────────────────────────────────────
    public Long getProjectId() {
        return projectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRepositoryUrl() {
        return repositoryUrl;
    }

    public void setRepositoryUrl(String repositoryUrl) {
        this.repositoryUrl = repositoryUrl;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    /** Replaces the tech stack, reusing the managed collection instance. */
    public void setTechStack(List<String> techStack) {
        if (this.techStack == null) {
            this.techStack = new ArrayList<>();
        }
        this.techStack.clear();
        if (techStack != null) {
            this.techStack.addAll(techStack);
        }
    }

    public Developer getOwner() {
        return owner;
    }

    public void setOwner(Developer owner) {
        this.owner = owner;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
