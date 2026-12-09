package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ─── Duplicate checks used on create (derived queries) ───────
    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByLinkedInURL(String linkedInURL);

    boolean existsByGithubInURL(String githubInURL);

    // ─── Duplicate checks used on update: ignore the record being updated ──
    boolean existsByEmailAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    boolean existsByLinkedInURLAndDeveloperIdNot(String linkedInURL, Long developerId);

    boolean existsByGithubInURLAndDeveloperIdNot(String githubInURL, Long developerId);

    /**
     * Developers having the given skill (case-insensitive exact match).
     * "skills" is an @ElementCollection, so we JOIN it; DISTINCT stops a
     * developer from appearing twice if the skill matches more than one entry.
     */
    @Query("""
            SELECT DISTINCT d FROM Developer d
            JOIN d.skills s
            WHERE LOWER(s) = LOWER(:skill)
            ORDER BY d.developerId
            """)
    List<Developer> findBySkill(@Param("skill") String skill);
}
