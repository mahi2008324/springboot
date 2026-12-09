package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.util.List;

/**
 * Request body for POST /api/v1/projects.
 * - Required: title (non-blank), ownerId (ID of an existing developer; 404 if unknown).
 * - Optional: description, repositoryUrl, techStack, status (defaults to PLANNED).
 *
 * The owner is referenced by ID only; it is resolved through DeveloperRepository.
 * A developer cannot own two projects with the same title (case-insensitive) -> 409.
 */
public record CreateProjectRequest(
        String title,
        String description,
        String repositoryUrl,
        ProjectStatus status,
        List<String> techStack,
        Long ownerId
) {
}
