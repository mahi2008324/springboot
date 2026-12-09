package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.util.List;

/**
 * Request body for PUT /api/v1/projects/{id} (full update).
 * - Required: title (non-blank), status.
 * - Optional: description, repositoryUrl, techStack. An omitted/null optional
 *   field is CLEARED (techStack becomes []), because PUT replaces the project.
 *
 * Differs from CreateProjectRequest: there is no ownerId. The owner is fixed
 * at creation and is preserved on every update, like the ID and createdAt.
 */
public record UpdateProjectRequest(
        String title,
        String description,
        String repositoryUrl,
        ProjectStatus status,
        List<String> techStack
) {
}
