package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummary;
import com.devconnect.DevConnect.model.Developer;

import java.util.List;

import static com.devconnect.DevConnect.mapper.MappingUtils.cleanList;
import static com.devconnect.DevConnect.mapper.MappingUtils.required;
import static com.devconnect.DevConnect.mapper.MappingUtils.trimToNull;

/**
 * Converts between Developer DTOs and the Developer entity.
 * Used only by the service layer. Never touches developerId, createdAt or updatedAt.
 */
public final class DeveloperMapper {

    private DeveloperMapper() {
    }

    /** Builds a new (unsaved) entity from a create request. */
    public static Developer toEntity(DeveloperRequest request) {
        Developer developer = new Developer();
        applyFull(developer, request);
        return developer;
    }

    /**
     * Copies every editable field from the request onto the entity (create / PUT).
     * Required fields are validated; optional fields that are null become null.
     */
    public static void applyFull(Developer developer, DeveloperRequest request) {
        developer.setName(required(request.name(), "name"));
        developer.setEmail(normalizeEmail(required(request.email(), "email")));
        developer.setPhoneNumber(required(request.phoneNumber(), "phoneNumber"));
        developer.setBio(required(request.bio(), "bio"));
        developer.setCity(trimToNull(request.city()));
        developer.setSkills(cleanList(request.skills()));
        developer.setLinkedInURL(trimToNull(request.linkedInUrl()));
        developer.setGithubInURL(trimToNull(request.githubUrl()));
        developer.setYearsOfExperience(request.yearsOfExperience());
    }

    /** Copies only the non-null fields of a PATCH request onto the entity. */
    public static void applyPatch(Developer developer, DeveloperPatchRequest patch) {
        if (patch.name() != null) {
            developer.setName(required(patch.name(), "name"));
        }
        if (patch.email() != null) {
            developer.setEmail(normalizeEmail(required(patch.email(), "email")));
        }
        if (patch.phoneNumber() != null) {
            developer.setPhoneNumber(required(patch.phoneNumber(), "phoneNumber"));
        }
        if (patch.bio() != null) {
            developer.setBio(required(patch.bio(), "bio"));
        }
        if (patch.city() != null) {
            developer.setCity(trimToNull(patch.city()));
        }
        if (patch.skills() != null) {
            developer.setSkills(cleanList(patch.skills()));
        }
        if (patch.linkedInUrl() != null) {
            developer.setLinkedInURL(trimToNull(patch.linkedInUrl()));
        }
        if (patch.githubUrl() != null) {
            developer.setGithubInURL(trimToNull(patch.githubUrl()));
        }
        if (patch.yearsOfExperience() != null) {
            developer.setYearsOfExperience(patch.yearsOfExperience());
        }
    }

    public static DeveloperResponse toResponse(Developer developer) {
        return new DeveloperResponse(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail(),
                developer.getPhoneNumber(),
                developer.getBio(),
                developer.getCity(),
                developer.getSkills() == null ? List.of() : List.copyOf(developer.getSkills()),
                developer.getLinkedInURL(),
                developer.getGithubInURL(),
                developer.getYearsOfExperience(),
                developer.getCreatedAt(),
                developer.getUpdatedAt()
        );
    }

    public static List<DeveloperResponse> toResponseList(List<Developer> developers) {
        return developers.stream().map(DeveloperMapper::toResponse).toList();
    }

    public static DeveloperSummary toSummary(Developer developer) {
        return new DeveloperSummary(developer.getDeveloperId(), developer.getName());
    }

    /** Emails are stored lower-case so the uniqueness check is case-insensitive. */
    private static String normalizeEmail(String email) {
        return email.toLowerCase();
    }
}
