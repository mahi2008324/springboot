package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Request body for POST /api/v1/developers (create) and
 * PUT /api/v1/developers/{id} (full update).
 *
 * The two operations share one DTO because their contracts are identical:
 * the client sends the complete editable profile.
 * - Required: name, email, phoneNumber, bio (non-blank).
 * - Optional: city, skills, linkedInUrl, githubUrl, yearsOfExperience.
 *   On PUT an omitted/null optional field is CLEARED (set to null; skills
 *   become an empty list), because PUT replaces the whole representation.
 *
 * developerId, createdAt and updatedAt are not accepted: they are server-controlled.
 */
public record DeveloperRequest(
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        List<String> skills,
        String linkedInUrl,
        String githubUrl,
        Double yearsOfExperience
) {
}
