package com.devconnect.DevConnect.service;

import java.util.List;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    ProjectResponse getProjectById(Long projectId);

    List<ProjectResponse> getProjectBySkill(String skill);

    List<ProjectResponse> getProjectByDeveloperId(Long developerId);

    ProjectResponse createProject(CreateProjectRequest request);

    ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request);

    ProjectResponse updateProject(Long projectId, PatchProjectRequest request);
}