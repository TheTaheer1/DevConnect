package com.devconnect.DevConnect.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.devconnect.DevConnect.model.Project;


@Repository
public interface  ProjectRepository extends JpaRepository<Project, Long>{

    @Query(value = """
            SELECT DISTINCT p.*
            FROM projects p
            JOIN project_skills ps ON ps.project_id = p.project_id
            WHERE LOWER(ps.skills) = LOWER(:skill)
            """, nativeQuery = true)
    List<Project> getProjectBySkill(@Param("skill") String skill);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.memberIds memberId "
            + "WHERE p.projectOwnerId = :developerId OR memberId = :developerId")
    List<Project> getProjectByDeveloperId(@Param("developerId") Long developerId);
}
