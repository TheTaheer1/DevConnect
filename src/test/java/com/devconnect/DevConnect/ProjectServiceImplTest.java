package com.devconnect.DevConnect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.impl.ProjectServiceImpl;

class ProjectServiceImplTest {

    @Test
    void createsAndFiltersProjects() {
        ProjectRepository repository = mock(ProjectRepository.class);
        ProjectServiceImpl service = new ProjectServiceImpl(repository);
        Project project = new Project();
        project.setProjectTitle("DevConnect");
        project.setSkills(List.of("Java", "Spring Boot"));
        project.setProjectOwnerId(7L);
        project.setMemberIds(List.of(8L));
        when(repository.save(any(Project.class))).thenAnswer(invocation -> {
            Project saved = invocation.getArgument(0);
            saved.setProjectId(1L);
            return saved;
        });
        when(repository.findAll()).thenReturn(List.of(project));
        when(repository.findById(1L)).thenReturn(Optional.of(project));
        when(repository.getProjectBySkill("Java")).thenReturn(List.of(project));
        when(repository.getProjectBySkill("Python")).thenReturn(List.of());
        when(repository.getProjectByDeveloperId(7L)).thenReturn(List.of(project));
        when(repository.getProjectByDeveloperId(8L)).thenReturn(List.of(project));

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
        ProjectRepository repository = mock(ProjectRepository.class);
        ProjectServiceImpl service = new ProjectServiceImpl(repository);
        Project original = new Project();
        original.setProjectTitle("Original");
        original.setProjectId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(original));
        when(repository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Project created = original;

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
        ProjectRepository repository = mock(ProjectRepository.class);
        ProjectServiceImpl service = new ProjectServiceImpl(repository);
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.getProjectById(404L)).getStatusCode());

        Project project = new Project();
        project.setProjectTitle("Original");
        project.setProjectId(1L);
        when(repository.findById(404L)).thenReturn(Optional.empty());
        when(repository.findById(1L)).thenReturn(Optional.of(project));
        when(repository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Map<String, Object> updates = new HashMap<>();
        updates.put("projectTitle", "Should not apply");
        updates.put("memberIds", List.of("not-an-id"));

        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                () -> service.updateProject(project.getProjectId(), updates)).getStatusCode());
        assertEquals("Original", service.getProjectById(project.getProjectId()).getProjectTitle());
    }
}
