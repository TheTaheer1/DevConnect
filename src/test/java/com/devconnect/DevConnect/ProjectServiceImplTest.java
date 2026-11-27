package com.devconnect.DevConnect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.impl.ProjectServiceImpl;

class ProjectServiceImplTest {

    @Test
    void createsAndRetrievesProjects() {
        ProjectServiceImpl service = new ProjectServiceImpl();
        Project project = new Project();
        project.setName("DevConnect");
        project.setTechStack(List.of("Java", "Spring Boot"));

        Project created = service.createProject(project);

        assertNotNull(created.getId());
        assertEquals(List.of(created), service.getAllProjects());
        assertEquals(created, service.getProjectById(created.getId()));
        assertEquals(List.of("Java", "Spring Boot"), created.getTechStack());
    }

    @Test
    void throwsNotFoundForUnknownProjectId() {
        ProjectServiceImpl service = new ProjectServiceImpl();

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getProjectById(404L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
