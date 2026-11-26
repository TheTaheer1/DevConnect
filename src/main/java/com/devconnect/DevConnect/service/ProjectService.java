package com.devconnect.DevConnect.service;

import java.util.List;

import com.devconnect.DevConnect.model.Project;

public interface ProjectService {

    List<Project> getAllProjects();

    Project getProjectById(Long id);

    Project createProject(Project project);
}
