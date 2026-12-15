package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.Impl.ProjectServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private DeveloperRepository developerRepository;

    @InjectMocks
    private ProjectServiceImpl projectService;

    private static Developer makeOwner(Long id, String name) {
        Developer dev = new Developer();
        dev.setDeveloperId(id);
        dev.setName(name);
        dev.setEmail("owner@example.com");
        dev.setPhoneNumber("9876543210");
        dev.setBio("bio");
        return dev;
    }

    private static Project makeProject(Long id, String title, Developer owner) throws Exception {
        Project project = new Project();
        Field f = Project.class.getDeclaredField("projectId");
        f.setAccessible(true);
        f.set(project, id);
        project.setTitle(title);
        project.setDescription("Platform");
        project.setRepositoryUrl("https://github.com/u/repo");
        project.setStatus(ProjectStatus.PLANNED);
        project.setTechStack(List.of("Java", "Spring Boot"));
        project.setOwner(owner);
        return project;
    }

    @Test
    void addProject_resolvesOwnerAndDefaultsStatusToPlanned() {
        Developer owner = makeOwner(1L, "Asha");
        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCase(1L, "DevConnect")).thenReturn(false);
        when(projectRepository.saveAndFlush(any(Project.class))).thenAnswer(inv -> {
            Project saved = inv.getArgument(0);
            Field f = Project.class.getDeclaredField("projectId");
            f.setAccessible(true);
            f.set(saved, 10L);
            return saved;
        });

        CreateProjectRequest request = new CreateProjectRequest(
                " DevConnect ", "Desc", "https://github.com/a/b", null,
                List.of("Java", "java", "React"), 1L
        );

        ProjectResponse response = projectService.addProject(request);

        assertThat(response.projectId()).isEqualTo(10L);
        assertThat(response.title()).isEqualTo("DevConnect");
        assertThat(response.status()).isEqualTo(ProjectStatus.PLANNED);
        assertThat(response.techStack()).containsExactly("Java", "React");
        assertThat(response.owner().developerId()).isEqualTo(1L);
        assertThat(response.owner().name()).isEqualTo("Asha");
    }

    @Test
    void addProject_throws404WhenOwnerNotFound() {
        when(developerRepository.findById(999L)).thenReturn(Optional.empty());

        CreateProjectRequest request = new CreateProjectRequest(
                "Ghost", null, null, null, null, 999L
        );

        assertThatThrownBy(() -> projectService.addProject(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void addProject_throws409OnDuplicateTitleForSameOwner() {
        Developer owner = makeOwner(1L, "Asha");
        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCase(1L, "DevConnect")).thenReturn(true);

        CreateProjectRequest request = new CreateProjectRequest(
                "DevConnect", null, null, null, null, 1L
        );

        assertThatThrownBy(() -> projectService.addProject(request))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void replaceProject_preservesOwnerAndClearsOptionalFields() throws Exception {
        Developer owner = makeOwner(1L, "Asha");
        Project existing = makeProject(10L, "DevConnect", owner);
        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(projectRepository.saveAndFlush(existing)).thenReturn(existing);

        UpdateProjectRequest request = new UpdateProjectRequest(
                "DevConnect v2", null, null, ProjectStatus.IN_PROGRESS, List.of("React")
        );

        ProjectResponse response = projectService.replaceProject(10L, request);

        assertThat(response.title()).isEqualTo("DevConnect v2");
        assertThat(response.status()).isEqualTo(ProjectStatus.IN_PROGRESS);
        assertThat(response.description()).isNull();
        assertThat(response.repositoryUrl()).isNull();
        assertThat(response.techStack()).containsExactly("React");
        assertThat(response.owner().developerId()).isEqualTo(1L);
    }

    @Test
    void replaceProject_throws400WhenStatusMissing() throws Exception {
        Developer owner = makeOwner(1L, "Asha");
        Project existing = makeProject(10L, "DevConnect", owner);
        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));

        UpdateProjectRequest request = new UpdateProjectRequest(
                "DevConnect v2", null, null, null, null
        );

        assertThatThrownBy(() -> projectService.replaceProject(10L, request))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void updateProject_patchChangesOnlyProvidedFields() throws Exception {
        Developer owner = makeOwner(1L, "Asha");
        Project existing = makeProject(10L, "DevConnect", owner);
        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(projectRepository.saveAndFlush(existing)).thenReturn(existing);

        ProjectPatchRequest patch = new ProjectPatchRequest(
                null, null, null, ProjectStatus.COMPLETED, null
        );

        ProjectResponse response = projectService.updateProject(10L, patch);

        assertThat(response.status()).isEqualTo(ProjectStatus.COMPLETED);
        assertThat(response.title()).isEqualTo("DevConnect");
        assertThat(response.description()).isEqualTo("Platform");
        assertThat(response.techStack()).containsExactly("Java", "Spring Boot");
    }

    @Test
    void getProjectsByDeveloperId_checksDeveloperExistence() throws Exception {
        when(developerRepository.existsById(999L)).thenReturn(false);
        assertThatThrownBy(() -> projectService.getProjectsByDeveloperId(999L))
                .isInstanceOf(ResourceNotFoundException.class);

        Developer owner = makeOwner(1L, "Asha");
        when(developerRepository.existsById(1L)).thenReturn(true);
        when(projectRepository.findByOwnerDeveloperIdOrderByProjectIdAsc(1L))
                .thenReturn(List.of(makeProject(10L, "DevConnect", owner)));

        List<ProjectResponse> result = projectService.getProjectsByDeveloperId(1L);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).owner().developerId()).isEqualTo(1L);
    }

    @Test
    void getProjectsBySkill_rejectsBlankSkill() {
        assertThatThrownBy(() -> projectService.getProjectsBySkill(" "))
                .isInstanceOf(InvalidRequestException.class);
    }
}
