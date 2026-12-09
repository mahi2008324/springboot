package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;

import java.util.List;

/** Project use cases. Same error conventions as DeveloperService. */
public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    ProjectResponse getProjectById(Long projectId);

    /** Projects whose tech stack contains the skill (case-insensitive). Empty list if none. */
    List<ProjectResponse> getProjectsBySkill(String skill);

    /** Projects owned by the developer. 404 if the developer does not exist, [] if they own none. */
    List<ProjectResponse> getProjectsByDeveloperId(Long developerId);

    ProjectResponse addProject(CreateProjectRequest request);

    ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request);

    ProjectResponse updateProject(Long projectId, ProjectPatchRequest patch);
}
