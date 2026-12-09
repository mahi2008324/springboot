package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    /** Projects owned by a developer, via the Project.owner relationship (owner_id FK). */
    List<Project> findByOwnerDeveloperIdOrderByProjectIdAsc(Long developerId);

    // ─── Duplicate rule: a developer cannot own two projects with the same title ──
    boolean existsByOwnerDeveloperIdAndTitleIgnoreCase(Long developerId, String title);

    boolean existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(
            Long developerId, String title, Long projectId);

    /**
     * Projects whose tech stack contains the given skill (case-insensitive).
     * DISTINCT prevents duplicate projects when joining the collection.
     */
    @Query("""
            SELECT DISTINCT p FROM Project p
            JOIN p.techStack t
            WHERE LOWER(t) = LOWER(:skill)
            ORDER BY p.projectId
            """)
    List<Project> findBySkill(@Param("skill") String skill);
}
