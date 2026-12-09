package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * HTTP layer for developers: binds input, delegates to the services, picks the status.
 * 404 / 409 / 400 come from the exceptions thrown by the service layer.
 */
@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    /*
    Constructor Injection
     */
    private final DeveloperService developerService;
    private final ProjectService projectService;

    public DeveloperController(DeveloperService developerService, ProjectService projectService) {
        this.developerService = developerService;
        this.projectService = projectService;
    }

    // GET /api/v1/developers -> 200
    @GetMapping
    public ResponseEntity<List<DeveloperResponse>> getDevelopers() {
        return ResponseEntity.ok(developerService.getAllDevelopers());
    }

    // GET /api/v1/developers/{id} -> 200 | 404
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperByID(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperByID(id));
    }

    // GET /api/v1/developers/search?skill=Java -> 200 (empty list if no match) | 400
    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponse>> getDevelopersBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(developerService.getDevelopersBySkill(skill));
    }

    // GET /api/v1/developers/{id}/projects -> 200 | 404 (unknown developer)
    @GetMapping("/{id}/projects")
    public ResponseEntity<List<ProjectResponse>> getProjectsByDeveloper(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectsByDeveloperId(id));
    }

    // POST /api/v1/developers -> 201 | 400 | 409
    @PostMapping
    public ResponseEntity<DeveloperResponse> addDeveloper(@RequestBody DeveloperRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(developerService.addDeveloper(request));
    }

    // PUT /api/v1/developers/{id} -> 200 | 400 | 404 | 409
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replaceDeveloper(@PathVariable Long id,
                                                              @RequestBody DeveloperRequest request) {
        return ResponseEntity.ok(developerService.replaceDeveloper(id, request));
    }

    // PATCH /api/v1/developers/{id} -> 200 | 400 | 404 | 409
    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(@PathVariable Long id,
                                                             @RequestBody DeveloperPatchRequest patch) {
        return ResponseEntity.ok(developerService.updateDeveloper(id, patch));
    }
}
