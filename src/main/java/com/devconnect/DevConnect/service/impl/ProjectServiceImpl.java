package com.devconnect.DevConnect.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;

@Service
public class ProjectServiceImpl implements ProjectService {

    private static final Set<String> PATCHABLE_FIELDS = Set.of(
            "projectTitle", "projectDescription", "skills", "projectOwnerId", "gitHubUrl", "memberIds");

    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @Override
    public List<Project> getAllProjects() {
        return new ArrayList<>(projectStore.values());
    }

    @Override
    public Project getProjectById(Long projectId) {
        Project project = projectStore.get(projectId);
        if (project == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found");
        }
        return project;
    }

    @Override
    public List<Project> getProjectBySkill(String skill) {
        return projectStore.values().stream()
                .filter(project -> project.getSkills().contains(skill))
                .toList();
    }

    @Override
    public List<Project> getProjectByDeveloperId(Long developerId) {
        return projectStore.values().stream()
                .filter(project -> developerId.equals(project.getProjectOwnerId())
                        || project.getMemberIds().contains(developerId))
                .toList();
    }

    @Override
    public synchronized Project createProject(Project project) {
        project.setProjectId(idCounter.getAndIncrement());
        if (project.getProjectCreatedAt() == null) {
            project.setProjectCreatedAt(java.time.LocalDateTime.now());
        }
        projectStore.put(project.getProjectId(), project);
        return project;
    }

    @Override
    public synchronized Project replaceProject(Long projectId, Project project) {
        Project existing = getProjectById(projectId);
        project.setProjectId(projectId);
        if (project.getProjectCreatedAt() == null) {
            project.setProjectCreatedAt(existing.getProjectCreatedAt());
        }
        projectStore.put(projectId, project);
        return project;
    }

    @Override
    public synchronized Project updateProject(Long projectId, Map<String, Object> updatedValues) {
        if (updatedValues == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Update body must be an object");
        }
        for (String field : updatedValues.keySet()) {
            if (!PATCHABLE_FIELDS.contains(field)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown field: " + field);
            }
        }

        Project project = getProjectById(projectId);
        validatePatch(updatedValues);

        if (updatedValues.containsKey("projectTitle")) {
            project.setProjectTitle((String) updatedValues.get("projectTitle"));
        }
        if (updatedValues.containsKey("projectDescription")) {
            project.setProjectDescription((String) updatedValues.get("projectDescription"));
        }
        if (updatedValues.containsKey("skills")) {
            project.setSkills(toStringList(updatedValues.get("skills"), "skills"));
        }
        if (updatedValues.containsKey("projectOwnerId")) {
            project.setProjectOwnerId(toLong(updatedValues.get("projectOwnerId"), "projectOwnerId"));
        }
        if (updatedValues.containsKey("gitHubUrl")) {
            project.setGitHubUrl((String) updatedValues.get("gitHubUrl"));
        }
        if (updatedValues.containsKey("memberIds")) {
            project.setMemberIds(toLongList(updatedValues.get("memberIds"), "memberIds"));
        }
        return project;
    }

    private void validatePatch(Map<String, Object> updatedValues) {
        for (String field : List.of("projectTitle", "projectDescription", "gitHubUrl")) {
            Object value = updatedValues.get(field);
            if (value != null && !(value instanceof String)) {
                throw badFieldType(field, "a string or null");
            }
        }
        if (updatedValues.containsKey("skills")) {
            toStringList(updatedValues.get("skills"), "skills");
        }
        if (updatedValues.containsKey("projectOwnerId")) {
            toLong(updatedValues.get("projectOwnerId"), "projectOwnerId");
        }
        if (updatedValues.containsKey("memberIds")) {
            toLongList(updatedValues.get("memberIds"), "memberIds");
        }
    }

    private List<String> toStringList(Object value, String field) {
        if (value == null) {
            return List.of();
        }
        if (!(value instanceof List<?> values)
                || values.stream().anyMatch(item -> !(item instanceof String))) {
            throw badFieldType(field, "an array of strings or null");
        }
        return values.stream().map(String.class::cast).toList();
    }

    private List<Long> toLongList(Object value, String field) {
        if (value == null) {
            return List.of();
        }
        if (!(value instanceof List<?> values)) {
            throw badFieldType(field, "an array of integers or null");
        }
        List<Long> result = new ArrayList<>();
        for (Object item : values) {
            result.add(toLong(item, field));
        }
        return result;
    }

    private Long toLong(Object value, String field) {
        if (value == null) {
            return null;
        }
        if (!(value instanceof Number number)) {
            throw badFieldType(field, "an integer or null");
        }
        try {
            return new BigDecimal(number.toString()).longValueExact();
        } catch (NumberFormatException | ArithmeticException exception) {
            throw badFieldType(field, "an integer or null");
        }
    }

    private ResponseStatusException badFieldType(String field, String expected) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must be " + expected);
    }
}