package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    public List<DeveloperResponse> getAllDevelopers() {
        return DeveloperMapper.toResponseList(
                developerRepository.findAll(Sort.by("developerId")));
    }

    @Override
    public DeveloperResponse getDeveloperByID(Long developerId) {
        return DeveloperMapper.toResponse(findDeveloper(developerId));
    }

    @Override
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new InvalidRequestException("Query parameter 'skill' must not be blank");
        }
        return DeveloperMapper.toResponseList(developerRepository.findBySkill(skill.trim()));
    }

    @Override
    @Transactional
    public DeveloperResponse addDeveloper(DeveloperRequest request) {
        Developer developer = DeveloperMapper.toEntity(request);
        checkDuplicates(developer, null);
        return DeveloperMapper.toResponse(save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long developerId, DeveloperRequest request) {
        Developer developer = findDeveloper(developerId);
        // Check uniqueness on the incoming values BEFORE changing the managed entity:
        // the exists-queries would otherwise auto-flush the dirty entity and hit the
        // DB unique constraint first. toEntity() also validates required fields.
        checkDuplicates(DeveloperMapper.toEntity(request), developerId);
        DeveloperMapper.applyFull(developer, request);   // ID and createdAt untouched
        return DeveloperMapper.toResponse(save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long developerId, DeveloperPatchRequest patch) {
        Developer developer = findDeveloper(developerId);
        // Preview the result on a detached copy of the unique fields, check it,
        // then apply the patch to the managed entity (see replaceDeveloper).
        Developer preview = copyUniqueFields(developer);
        DeveloperMapper.applyPatch(preview, patch);
        checkDuplicates(preview, developerId);
        DeveloperMapper.applyPatch(developer, patch);    // only provided fields change
        return DeveloperMapper.toResponse(save(developer));
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", developerId));
    }

    /** New, unmanaged Developer holding only the current values of the unique fields. */
    private static Developer copyUniqueFields(Developer source) {
        Developer copy = new Developer();
        copy.setEmail(source.getEmail());
        copy.setPhoneNumber(source.getPhoneNumber());
        copy.setLinkedInURL(source.getLinkedInURL());
        copy.setGithubInURL(source.getGithubInURL());
        return copy;
    }

    /**
     * Unique fields: email, phoneNumber, linkedInUrl, githubUrl.
     * excludeId is the developer being updated (null on create), so a developer
     * does not conflict with itself.
     */
    private void checkDuplicates(Developer d, Long excludeId) {
        boolean create = excludeId == null;

        if (create ? developerRepository.existsByEmail(d.getEmail())
                   : developerRepository.existsByEmailAndDeveloperIdNot(d.getEmail(), excludeId)) {
            throw new DuplicateResourceException("A developer with email '" + d.getEmail() + "' already exists");
        }
        if (create ? developerRepository.existsByPhoneNumber(d.getPhoneNumber())
                   : developerRepository.existsByPhoneNumberAndDeveloperIdNot(d.getPhoneNumber(), excludeId)) {
            throw new DuplicateResourceException("A developer with phone number '" + d.getPhoneNumber() + "' already exists");
        }
        if (d.getLinkedInURL() != null
                && (create ? developerRepository.existsByLinkedInURL(d.getLinkedInURL())
                           : developerRepository.existsByLinkedInURLAndDeveloperIdNot(d.getLinkedInURL(), excludeId))) {
            throw new DuplicateResourceException("A developer with this LinkedIn URL already exists");
        }
        if (d.getGithubInURL() != null
                && (create ? developerRepository.existsByGithubInURL(d.getGithubInURL())
                           : developerRepository.existsByGithubInURLAndDeveloperIdNot(d.getGithubInURL(), excludeId))) {
            throw new DuplicateResourceException("A developer with this GitHub URL already exists");
        }
    }

    /** Flushes immediately so a unique-constraint race also surfaces as 409, not 500. */
    private Developer save(Developer developer) {
        try {
            return developerRepository.saveAndFlush(developer);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("Developer conflicts with an existing record");
        }
    }
}
