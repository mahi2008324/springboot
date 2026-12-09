package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{id} (partial update).
 * - Omitted field -> unchanged. Explicit null -> also unchanged (PATCH never
 *   clears a value; use PUT for that).
 * - title: if present must be non-blank and unique for the owner (409).
 * - techStack: if present REPLACES the list; [] removes all entries.
 * - The owner cannot be changed.
 */
public record ProjectPatchRequest(
        String title,
        String description,
        String repositoryUrl,
        ProjectStatus status,
        List<String> techStack
) {
}
