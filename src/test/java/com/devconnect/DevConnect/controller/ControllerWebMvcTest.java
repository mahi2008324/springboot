package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummary;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({DeveloperController.class, ProjectController.class})
class ControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeveloperService developerService;

    @MockitoBean
    private ProjectService projectService;

    private static DeveloperResponse sampleDeveloper() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 15, 10, 0);
        return new DeveloperResponse(
                1L, "Asha Rao", "asha.rao@example.com", "9876543210",
                "Backend developer", "Pune", List.of("Java", "Spring Boot"),
                "https://linkedin.com/in/asha", "https://github.com/asha",
                3.5, now, now
        );
    }

    private static ProjectResponse sampleProject() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 15, 10, 5);
        return new ProjectResponse(
                10L, "DevConnect", "Platform", "https://github.com/asha/devconnect",
                ProjectStatus.PLANNED, List.of("Java", "Spring Boot"),
                new DeveloperSummary(1L, "Asha Rao"), now, now
        );
    }

    @Test
    void developerCrudAndSearchEndpointsReturnExpectedStatusAndDtoShape() throws Exception {
        when(developerService.addDeveloper(any())).thenReturn(sampleDeveloper());
        when(developerService.getAllDevelopers()).thenReturn(List.of(sampleDeveloper()));
        when(developerService.getDeveloperByID(1L)).thenReturn(sampleDeveloper());
        when(developerService.replaceDeveloper(eq(1L), any())).thenReturn(sampleDeveloper());
        when(developerService.updateDeveloper(eq(1L), any())).thenReturn(sampleDeveloper());
        when(developerService.getDevelopersBySkill("java")).thenReturn(List.of(sampleDeveloper()));
        when(projectService.getProjectsByDeveloperId(1L)).thenReturn(List.of(sampleProject()));

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asha Rao","email":"asha.rao@example.com","phoneNumber":"9876543210","bio":"Backend developer"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.developerId").value(1))
                .andExpect(jsonPath("$.email").value("asha.rao@example.com"));

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].developerId").value(1));

        mockMvc.perform(get("/api/v1/developers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asha Rao"));

        mockMvc.perform(put("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asha Rao","email":"asha.rao@example.com","phoneNumber":"9876543210","bio":"Backend developer"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.developerId").value(1));

        mockMvc.perform(patch("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"city":"Bengaluru"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.developerId").value(1));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].developerId").value(1));

        mockMvc.perform(get("/api/v1/developers/1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(10))
                .andExpect(jsonPath("$[0].owner.developerId").value(1));
    }

    @Test
    void projectCrudAndSearchEndpointsReturnExpectedStatusAndDtoShape() throws Exception {
        when(projectService.addProject(any())).thenReturn(sampleProject());
        when(projectService.getAllProjects()).thenReturn(List.of(sampleProject()));
        when(projectService.getProjectById(10L)).thenReturn(sampleProject());
        when(projectService.replaceProject(eq(10L), any())).thenReturn(sampleProject());
        when(projectService.updateProject(eq(10L), any())).thenReturn(sampleProject());
        when(projectService.getProjectsBySkill("Java")).thenReturn(List.of(sampleProject()));
        when(projectService.getProjectsByDeveloperId(1L)).thenReturn(List.of(sampleProject()));

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"DevConnect","ownerId":1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").value(10))
                .andExpect(jsonPath("$.owner.developerId").value(1))
                .andExpect(jsonPath("$.owner.name").value("Asha Rao"));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(10));

        mockMvc.perform(get("/api/v1/projects/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("DevConnect"));

        mockMvc.perform(put("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"DevConnect","status":"IN_PROGRESS"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(10));

        mockMvc.perform(patch("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"COMPLETED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(10));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(10));

        mockMvc.perform(get("/api/v1/projects/developer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(10));
    }

    @Test
    void errorStatusesMapTo400_404_409() throws Exception {
        when(developerService.getDeveloperByID(999L)).thenThrow(new ResourceNotFoundException("Developer", 999L));
        when(developerService.addDeveloper(any())).thenThrow(new DuplicateResourceException("Duplicate email"));
        when(projectService.getProjectsBySkill(" ")).thenThrow(new InvalidRequestException("blank skill"));

        mockMvc.perform(get("/api/v1/developers/999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asha","email":"a@b.com","phoneNumber":"111","bio":"bio"}
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/projects/search").param("skill", " "))
                .andExpect(status().isBadRequest());
    }
}
