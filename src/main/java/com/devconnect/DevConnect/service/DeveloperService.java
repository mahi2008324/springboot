package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;

import java.util.List;

/**
 * Developer use cases. Works only with DTOs at its boundary.
 * Missing records -> ResourceNotFoundException (404),
 * uniqueness violations -> DuplicateResourceException (409),
 * missing/blank required input -> InvalidRequestException (400).
 */
public interface DeveloperService {

    /** Returns all developers, ordered by ID. Empty list if there are none. */
    List<DeveloperResponse> getAllDevelopers();

    DeveloperResponse getDeveloperByID(Long developerId);

    /** Developers having the given skill (case-insensitive). Empty list if none match. */
    List<DeveloperResponse> getDevelopersBySkill(String skill);

    DeveloperResponse addDeveloper(DeveloperRequest request);

    DeveloperResponse replaceDeveloper(Long developerId, DeveloperRequest request);

    DeveloperResponse updateDeveloper(Long developerId, DeveloperPatchRequest patch);
}
