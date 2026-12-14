package com.devconnect.DevConnect.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.devconnect.DevConnect.model.Project;


@Repository
public interface  ProjectRepository extends JpaRepository<Project, Long>{

    @Query("SELECT DISTINCT p FROM Project p JOIN p.skills skill "
            + "WHERE LOWER(skill) = LOWER(:skill)")
    List<Project> getProjectBySkill(@Param("skill") String skill);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members member "
            + "WHERE p.projectOwner.id = :developerId OR member.developer.id = :developerId")
    List<Project> getProjectByDeveloperId(@Param("developerId") Long developerId);
}
