package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.Impl.DeveloperServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeveloperServiceTest {

    @Mock
    private DeveloperRepository developerRepository;

    @InjectMocks
    private DeveloperServiceImpl developerService;

    private static Developer makeDeveloper(Long id, String name, String email, String phone) {
        Developer dev = new Developer();
        dev.setDeveloperId(id);
        dev.setName(name);
        dev.setEmail(email);
        dev.setPhoneNumber(phone);
        dev.setBio("Backend dev");
        dev.setCity("Pune");
        dev.setSkills(List.of("Java", "Spring Boot"));
        dev.setLinkedInURL("https://linkedin.com/in/asha");
        dev.setGithubInURL("https://github.com/asha");
        dev.setYearsOfExperience(3.5);
        return dev;
    }

    @Test
    void addDeveloper_normalizesEmailAndCleansSkills() {
        DeveloperRequest request = new DeveloperRequest(
                " Asha Rao ",
                "ASHA.RAO@Example.COM",
                "9876543210",
                "Backend developer",
                " Pune ",
                List.of("Java", " java ", "  ", "Spring Boot"),
                "https://linkedin.com/in/asha",
                "https://github.com/asha",
                3.5
        );

        when(developerRepository.saveAndFlush(any(Developer.class))).thenAnswer(inv -> {
            Developer saved = inv.getArgument(0);
            saved.setDeveloperId(1L);
            return saved;
        });

        DeveloperResponse response = developerService.addDeveloper(request);

        assertThat(response.developerId()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Asha Rao");
        assertThat(response.email()).isEqualTo("asha.rao@example.com");
        assertThat(response.city()).isEqualTo("Pune");
        assertThat(response.skills()).containsExactly("Java", "Spring Boot");
    }

    @Test
    void addDeveloper_throws400WhenRequiredFieldBlank() {
        DeveloperRequest request = new DeveloperRequest(
                "   ", "a@b.com", "9999999999", "bio", null, null, null, null, null
        );

        assertThatThrownBy(() -> developerService.addDeveloper(request))
                .isInstanceOf(InvalidRequestException.class);
        verifyNoInteractions(developerRepository);
    }

    @Test
    void addDeveloper_throws409OnDuplicateEmail() {
        DeveloperRequest request = new DeveloperRequest(
                "Asha", "asha@example.com", "9876543210", "bio", null, null, null, null, null
        );
        when(developerRepository.existsByEmail("asha@example.com")).thenReturn(true);

        assertThatThrownBy(() -> developerService.addDeveloper(request))
                .isInstanceOf(DuplicateResourceException.class);
        verify(developerRepository, never()).saveAndFlush(any());
    }

    @Test
    void getAllDevelopers_returnsSortedList() {
        when(developerRepository.findAll(Sort.by("developerId")))
                .thenReturn(List.of(makeDeveloper(1L, "Asha", "asha@example.com", "111")));

        List<DeveloperResponse> result = developerService.getAllDevelopers();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).developerId()).isEqualTo(1L);
    }

    @Test
    void getDeveloperById_throws404WhenMissing() {
        when(developerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> developerService.getDeveloperByID(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void replaceDeveloper_clearsOmittedOptionalFieldsAndKeepsId() {
        Developer existing = makeDeveloper(1L, "Asha", "asha@example.com", "9876543210");
        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.saveAndFlush(existing)).thenReturn(existing);

        DeveloperRequest putRequest = new DeveloperRequest(
                "Asha R.", "asha@example.com", "9876543210", "Full-stack",
                null, null, null, null, null
        );

        DeveloperResponse response = developerService.replaceDeveloper(1L, putRequest);

        assertThat(response.developerId()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Asha R.");
        assertThat(response.city()).isNull();
        assertThat(response.skills()).isEmpty();
        assertThat(response.linkedInUrl()).isNull();
        assertThat(response.githubUrl()).isNull();
        assertThat(response.yearsOfExperience()).isNull();
    }

    @Test
    void updateDeveloper_patchIgnoresNullAndOmittedFields() {
        Developer existing = makeDeveloper(1L, "Asha", "asha@example.com", "9876543210");
        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.saveAndFlush(existing)).thenReturn(existing);

        DeveloperPatchRequest patch = new DeveloperPatchRequest(
                null, null, null, null, "Bengaluru", null, null, null, null
        );

        DeveloperResponse response = developerService.updateDeveloper(1L, patch);

        assertThat(response.city()).isEqualTo("Bengaluru");
        assertThat(response.name()).isEqualTo("Asha");
        assertThat(response.bio()).isEqualTo("Backend dev");
        assertThat(response.skills()).containsExactly("Java", "Spring Boot");
    }

    @Test
    void updateDeveloper_patchRejectsBlankRequiredField() {
        Developer existing = makeDeveloper(1L, "Asha", "asha@example.com", "9876543210");
        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));

        DeveloperPatchRequest patch = new DeveloperPatchRequest(
                "  ", null, null, null, null, null, null, null, null
        );

        assertThatThrownBy(() -> developerService.updateDeveloper(1L, patch))
                .isInstanceOf(InvalidRequestException.class);
        verify(developerRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateDeveloper_patchThrows409OnTakenEmail() {
        Developer existing = makeDeveloper(1L, "Asha", "asha@example.com", "9876543210");
        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.existsByEmailAndDeveloperIdNot("ravi@example.com", 1L)).thenReturn(true);

        DeveloperPatchRequest patch = new DeveloperPatchRequest(
                null, "ravi@example.com", null, null, null, null, null, null, null
        );

        assertThatThrownBy(() -> developerService.updateDeveloper(1L, patch))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void getDevelopersBySkill_rejectsBlankAndTrimsQuery() {
        assertThatThrownBy(() -> developerService.getDevelopersBySkill("   "))
                .isInstanceOf(InvalidRequestException.class);

        when(developerRepository.findBySkill("Java"))
                .thenReturn(List.of(makeDeveloper(1L, "Asha", "asha@example.com", "9876543210")));

        List<DeveloperResponse> result = developerService.getDevelopersBySkill(" Java ");
        assertThat(result).hasSize(1);
        verify(developerRepository).findBySkill("Java");
    }
}
