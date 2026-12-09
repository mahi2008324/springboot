package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Request body for PATCH /api/v1/developers/{id} (partial update).
 *
 * Every field is optional.
 * - Omitted field  -> unchanged.
 * - Explicit null  -> treated the same as omitted (unchanged). PATCH never
 *   clears a value; use PUT to clear an optional field.
 * - name, email, phoneNumber, bio: if present they must be non-blank.
 * - skills: if present, REPLACES the whole skill list; [] removes all skills.
 * - email / phoneNumber / linkedInUrl / githubUrl must stay unique (409 otherwise).
 */
public record DeveloperPatchRequest(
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
