package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummary;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Project returned by every project endpoint (single object and lists).
 * The owner is a bounded DeveloperSummary (id + name), not the Developer entity.
 */
public record ProjectResponse(
        Long projectId,
        String title,
        String description,
        String repositoryUrl,
        ProjectStatus status,
        List<String> techStack,
        DeveloperSummary owner,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
