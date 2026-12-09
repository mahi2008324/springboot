package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.util.List;

import static com.devconnect.DevConnect.mapper.MappingUtils.cleanList;
import static com.devconnect.DevConnect.mapper.MappingUtils.required;
import static com.devconnect.DevConnect.mapper.MappingUtils.trimToNull;

/**
 * Converts between Project DTOs and the Project entity. Used by the service layer.
 * The owner is passed in already resolved by the service (via DeveloperRepository).
 */
public final class ProjectMapper {

    private ProjectMapper() {
    }

    public static Project toEntity(CreateProjectRequest request, Developer owner) {
        Project project = new Project();
        project.setTitle(required(request.title(), "title"));
        project.setDescription(trimToNull(request.description()));
        project.setRepositoryUrl(trimToNull(request.repositoryUrl()));
        project.setStatus(request.status() == null ? ProjectStatus.PLANNED : request.status());
        project.setTechStack(cleanList(request.techStack()));
        project.setOwner(owner);
        return project;
    }

    /** PUT: replaces every editable field. Owner, ID and createdAt are preserved. */
    public static void applyFull(Project project, UpdateProjectRequest request) {
        if (request.status() == null) {
            throw new InvalidRequestException("'status' is required for a full update");
        }
        project.setTitle(required(request.title(), "title"));
        project.setDescription(trimToNull(request.description()));
        project.setRepositoryUrl(trimToNull(request.repositoryUrl()));
        project.setStatus(request.status());
        project.setTechStack(cleanList(request.techStack()));
    }

    /** PATCH: copies only non-null fields. */
    public static void applyPatch(Project project, ProjectPatchRequest patch) {
        if (patch.title() != null) {
            project.setTitle(required(patch.title(), "title"));
        }
        if (patch.description() != null) {
            project.setDescription(trimToNull(patch.description()));
        }
        if (patch.repositoryUrl() != null) {
            project.setRepositoryUrl(trimToNull(patch.repositoryUrl()));
        }
        if (patch.status() != null) {
            project.setStatus(patch.status());
        }
        if (patch.techStack() != null) {
            project.setTechStack(cleanList(patch.techStack()));
        }
    }

    public static ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getProjectId(),
                project.getTitle(),
                project.getDescription(),
                project.getRepositoryUrl(),
                project.getStatus(),
                project.getTechStack() == null ? List.of() : List.copyOf(project.getTechStack()),
                DeveloperMapper.toSummary(project.getOwner()),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }

    public static List<ProjectResponse> toResponseList(List<Project> projects) {
        return projects.stream().map(ProjectMapper::toResponse).toList();
    }
}
