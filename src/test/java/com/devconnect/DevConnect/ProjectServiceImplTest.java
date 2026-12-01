package com.devconnect.DevConnect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.impl.ProjectServiceImpl;

class ProjectServiceImplTest {

    @Test
    void createsAndFiltersProjects() {
        ProjectServiceImpl service = new ProjectServiceImpl();
        Project project = new Project();
        project.setProjectTitle("DevConnect");
        project.setSkills(List.of("Java", "Spring Boot"));
        project.setProjectOwnerId(7L);
        project.setMemberIds(List.of(8L));

        Project created = service.createProject(project);

        assertEquals(1L, created.getProjectId());
        assertNotNull(created.getProjectCreatedAt());
        assertEquals(List.of(created), service.getAllProjects());
        assertEquals(created, service.getProjectById(created.getProjectId()));
        assertEquals(List.of(created), service.getProjectBySkill("Java"));
        assertEquals(List.of(created), service.getProjectByDeveloperId(8L));
        assertEquals(List.of(created), service.getProjectByDeveloperId(7L));
        assertEquals(List.of(), service.getProjectBySkill("Python"));
    }

    @Test
    void replacesAndPatchesProjects() {
        ProjectServiceImpl service = new ProjectServiceImpl();
        Project original = new Project();
        original.setProjectTitle("Original");
        Project created = service.createProject(original);

        Project replacement = new Project();
        replacement.setProjectTitle("Replacement");
        Project replaced = service.replaceProject(created.getProjectId(), replacement);
        assertEquals("Replacement", replaced.getProjectTitle());
        assertEquals(created.getProjectCreatedAt(), replaced.getProjectCreatedAt());

        Map<String, Object> updates = new HashMap<>();
        updates.put("projectTitle", "Updated");
        updates.put("memberIds", List.of(9L, 10L));
        Project updated = service.updateProject(created.getProjectId(), updates);
        assertEquals("Updated", updated.getProjectTitle());
        assertEquals(List.of(9L, 10L), updated.getMemberIds());
    }

    @Test
    void rejectsUnknownProjectsAndInvalidPatches() {
        ProjectServiceImpl service = new ProjectServiceImpl();
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.getProjectById(404L)).getStatusCode());

        Project project = new Project();
        project.setProjectTitle("Original");
        service.createProject(project);
        Map<String, Object> updates = new HashMap<>();
        updates.put("projectTitle", "Should not apply");
        updates.put("memberIds", List.of("not-an-id"));

        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                () -> service.updateProject(project.getProjectId(), updates)).getStatusCode());
        assertEquals("Original", service.getProjectById(project.getProjectId()).getProjectTitle());
    }
}
