package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    public List<ProjectResponse> getAllProjects() {
        return ProjectMapper.toResponseList(projectRepository.findAll(Sort.by("projectId")));
    }

    @Override
    public ProjectResponse getProjectById(Long projectId) {
        return ProjectMapper.toResponse(findProject(projectId));
    }

    @Override
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new InvalidRequestException("Query parameter 'skill' must not be blank");
        }
        return ProjectMapper.toResponseList(projectRepository.findBySkill(skill.trim()));
    }

    @Override
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", developerId);
        }
        return ProjectMapper.toResponseList(
                projectRepository.findByOwnerDeveloperIdOrderByProjectIdAsc(developerId));
    }

    @Override
    @Transactional
    public ProjectResponse addProject(CreateProjectRequest request) {
        if (request.ownerId() == null) {
            throw new InvalidRequestException("'ownerId' is required");
        }
        // Resolve the related entity through its repository before assigning it.
        Developer owner = developerRepository.findById(request.ownerId())
                .orElseThrow(() -> new ResourceNotFoundException("Developer", request.ownerId()));

        Project project = ProjectMapper.toEntity(request, owner);
        if (projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCase(
                owner.getDeveloperId(), project.getTitle())) {
            throw duplicateTitle(owner.getDeveloperId(), project.getTitle());
        }
        return ProjectMapper.toResponse(save(project));
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request) {
        Project project = findProject(projectId);
        // Check the incoming title BEFORE mutating the managed entity, so the
        // exists-query does not auto-flush a conflicting row first.
        checkTitleUnique(project, request.title());
        ProjectMapper.applyFull(project, request);   // owner, ID, createdAt preserved
        return ProjectMapper.toResponse(save(project));
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, ProjectPatchRequest patch) {
        Project project = findProject(projectId);
        if (patch.title() != null) {
            checkTitleUnique(project, patch.title());
        }
        ProjectMapper.applyPatch(project, patch);
        return ProjectMapper.toResponse(save(project));
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
    }

    /** 409 if the owner already has another project with this title (blank titles are left to the mapper's 400). */
    private void checkTitleUnique(Project project, String newTitle) {
        if (newTitle == null || newTitle.isBlank()) {
            return;
        }
        String title = newTitle.trim();
        if (projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(
                project.getOwner().getDeveloperId(), title, project.getProjectId())) {
            throw duplicateTitle(project.getOwner().getDeveloperId(), title);
        }
    }

    private DuplicateResourceException duplicateTitle(Long ownerId, String title) {
        return new DuplicateResourceException("Developer " + ownerId
                + " already owns a project titled '" + title + "'");
    }

    private Project save(Project project) {
        try {
            return projectRepository.saveAndFlush(project);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("Project conflicts with an existing record");
        }
    }
}
