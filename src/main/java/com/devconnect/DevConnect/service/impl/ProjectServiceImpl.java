package com.devconnect.DevConnect.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    @Autowired
    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public ProjectResponse getProjectById(Long projectId) {
        return toResponse(projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found")));
    }

    @Override
    public List<ProjectResponse> getProjectBySkill(String skill) {
        return projectRepository.getProjectBySkill(skill).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Developer not found: " + developerId);
        }
        return projectRepository.getProjectByDeveloperId(developerId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        Project project = new Project();
        project.setProjectTitle(required(request.getProjectTitle(), "projectTitle"));
        project.setProjectDescription(required(request.getProjectDescription(), "projectDescription"));
        project.setSkills(request.getSkills());
        project.setGitHubUrl(request.getGitHubUrl());
        project.setProjectOwner(resolveDeveloper(requiredOwnerId(request.getProjectOwnerId())));
        applyMembers(project, request.getMemberIds());
        return toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));

        project.setProjectTitle(required(request.getProjectTitle(), "projectTitle"));
        project.setProjectDescription(required(request.getProjectDescription(), "projectDescription"));
        project.setSkills(request.getSkills());
        project.setGitHubUrl(request.getGitHubUrl());
        project.setProjectOwner(resolveDeveloper(requiredOwnerId(request.getProjectOwnerId())));
        applyMembers(project, request.getMemberIds());
        return toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));

        if (request.getProjectTitle() != null) project.setProjectTitle(request.getProjectTitle());
        if (request.getProjectDescription() != null) project.setProjectDescription(request.getProjectDescription());
        if (request.getSkills() != null) project.setSkills(request.getSkills());
        if (request.getGitHubUrl() != null) project.setGitHubUrl(request.getGitHubUrl());
        if (request.getProjectOwnerId() != null) {
            project.setProjectOwner(resolveDeveloper(request.getProjectOwnerId()));
        }
        if (request.getMemberIds() != null) applyMembers(project, request.getMemberIds());
        return toResponse(projectRepository.save(project));
    }

    private Developer resolveDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Developer not found: " + developerId));
    }

    private Long requiredOwnerId(Long ownerId) {
        if (ownerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "projectOwnerId is required");
        }
        return ownerId;
    }

    private void applyMembers(Project project, List<Long> memberIds) {
        if (memberIds == null) {
            memberIds = List.of();
        }

        java.util.Set<Long> desiredMemberIds = memberIds.stream()
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new));

        project.getMembers().removeIf(member ->
                member.getDeveloper() == null
                        || !desiredMemberIds.contains(member.getDeveloper().getId()));

        java.util.Set<Long> existingMemberIds = project.getMembers().stream()
                .map(ProjectMember::getDeveloper)
                .filter(java.util.Objects::nonNull)
                .map(Developer::getId)
                .collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new));

        for (Long memberId : desiredMemberIds) {
            if (existingMemberIds.contains(memberId)) {
                continue;
            }
            Developer member = resolveDeveloper(memberId);
            ProjectMember projectMember = new ProjectMember();
            projectMember.setDeveloper(member);
            projectMember.setProject(project);
            projectMember.setRole(ProjectMemberRole.MEMBER);
            project.getMembers().add(projectMember);
        }
    }

    private String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        }
        return value;
    }

    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setProjectOwnerId(project.getProjectOwnerId());
        response.setSkills(project.getSkills());
        response.setGitHubUrl(project.getGitHubUrl());
        response.setMemberIds(project.getMemberIds());
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        return response;
    }
}
