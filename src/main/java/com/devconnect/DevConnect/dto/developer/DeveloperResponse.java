package com.devconnect.DevConnect.dto.developer;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Developer profile returned by every developer endpoint (single object and lists).
 * Contains no project data, so there is no recursive relationship in the JSON.
 */
public record DeveloperResponse(
        Long developerId,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        List<String> skills,
        String linkedInUrl,
        String githubUrl,
        Double yearsOfExperience,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
