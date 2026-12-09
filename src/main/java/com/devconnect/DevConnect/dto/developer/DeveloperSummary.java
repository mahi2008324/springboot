package com.devconnect.DevConnect.dto.developer;

/**
 * Small, bounded view of a developer, embedded in other responses
 * (e.g. a project's owner) instead of the full entity graph.
 */
public record DeveloperSummary(
        Long developerId,
        String name
) {
}
