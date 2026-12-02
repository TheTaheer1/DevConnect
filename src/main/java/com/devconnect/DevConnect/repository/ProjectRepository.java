package com.devconnect.DevConnect.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.devconnect.DevConnect.model.Project;


@Repository
public interface  ProjectRepository extends JpaRepository<Project, Long>{

}
