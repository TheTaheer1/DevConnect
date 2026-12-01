package com.devconnect.DevConnect.service;

import java.util.List;
import java.util.Map;

import com.devconnect.DevConnect.model.Project;

public interface ProjectService {

    public List<Project> getAllProjects();

    public Project getProjectById(Long projectId);

    public List<Project> getProjectBySkill(String skill);

    public List<Project> getProjectByDeveloperId(Long developerId);

    public Project createProject(Project project);

    public Project replaceProject(Long projectId, Project project);

    public Project updateProject(Long projectId, Map<String, Object> updatedValues);
}