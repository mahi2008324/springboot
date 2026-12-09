package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // GET /api/v1/projects -> 200
    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    // GET /api/v1/projects/{id} -> 200 | 404
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    // GET /api/v1/projects/search?skill=React -> 200 (empty list if no match) | 400
    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponse>> getProjectsBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(projectService.getProjectsBySkill(skill));
    }

    // GET /api/v1/projects/developer/{developerId} -> 200 | 404
    // (same result as GET /api/v1/developers/{id}/projects)
    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectResponse>> getProjectsByDeveloper(@PathVariable Long developerId) {
        return ResponseEntity.ok(projectService.getProjectsByDeveloperId(developerId));
    }

    // POST /api/v1/projects -> 201 | 400 | 404 (unknown ownerId) | 409
    @PostMapping
    public ResponseEntity<ProjectResponse> addProject(@RequestBody CreateProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.addProject(request));
    }

    // PUT /api/v1/projects/{id} -> 200 | 400 | 404 | 409
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> replaceProject(@PathVariable Long id,
                                                          @RequestBody UpdateProjectRequest request) {
        return ResponseEntity.ok(projectService.replaceProject(id, request));
    }

    // PATCH /api/v1/projects/{id} -> 200 | 400 | 404 | 409
    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable Long id,
                                                         @RequestBody ProjectPatchRequest patch) {
        return ResponseEntity.ok(projectService.updateProject(id, patch));
    }
}
