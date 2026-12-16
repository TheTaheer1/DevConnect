package com.devconnect.DevConnect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.impl.ProjectServiceImpl;

class ProjectServiceImplTest {

    @Test
    void createsMapsAndSearchesProject() {
        ProjectRepository projectRepository = mock(ProjectRepository.class);
        DeveloperRepository developerRepository = mock(DeveloperRepository.class);
        ProjectServiceImpl service = new ProjectServiceImpl(projectRepository, developerRepository);

        Developer owner = new Developer("Owner", "owner@example.com", "+91-1111111111");
        owner.setId(7L);
        Developer member = new Developer("Member", "member@example.com", "+91-2222222222");
        member.setId(8L);
        when(developerRepository.findById(7L)).thenReturn(Optional.of(owner));
        when(developerRepository.findById(8L)).thenReturn(Optional.of(member));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> {
            Project project = invocation.getArgument(0);
            project.setProjectId(1L);
            return project;
        });

        CreateProjectRequest request = new CreateProjectRequest();
        request.setProjectTitle("DevConnect");
        request.setProjectDescription("Spring project");
        request.setProjectOwnerId(7L);
        request.setMemberIds(List.of(8L));
        request.setSkills(List.of("Java"));

        var created = service.createProject(request);
        assertEquals(1L, created.getProjectId());
        assertEquals(7L, created.getProjectOwnerId());
        assertEquals(List.of(8L), created.getMemberIds());
    }

    @Test
    void replacesAndPatchesProjectWithoutChangingCreatedId() {
        ProjectRepository projectRepository = mock(ProjectRepository.class);
        DeveloperRepository developerRepository = mock(DeveloperRepository.class);
        ProjectServiceImpl service = new ProjectServiceImpl(projectRepository, developerRepository);
        Developer owner = new Developer("Owner", "owner@example.com", "+91-1111111111");
        owner.setId(7L);
        Project project = new Project();
        project.setProjectId(1L);
        project.setProjectTitle("Original");
        project.setProjectDescription("Description");
        project.setProjectOwner(owner);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(developerRepository.findById(7L)).thenReturn(Optional.of(owner));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateProjectRequest put = new UpdateProjectRequest();
        put.setProjectTitle("Replacement");
        put.setProjectDescription("Updated description");
        put.setProjectOwnerId(7L);
        var replaced = service.replaceProject(1L, put);
        assertEquals("Replacement", replaced.getProjectTitle());
        assertEquals(1L, replaced.getProjectId());

        PatchProjectRequest patch = new PatchProjectRequest();
        patch.setProjectTitle("Patched");
        patch.setProjectDescription(null);
        var updated = service.updateProject(1L, patch);
        assertEquals("Patched", updated.getProjectTitle());
        assertEquals("Updated description", updated.getProjectDescription());
    }

    @Test
    void rejectsUnknownProjectAndMissingOwner() {
        ProjectRepository projectRepository = mock(ProjectRepository.class);
        DeveloperRepository developerRepository = mock(DeveloperRepository.class);
        ProjectServiceImpl service = new ProjectServiceImpl(projectRepository, developerRepository);
        when(projectRepository.findById(404L)).thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class,
                        () -> service.getProjectById(404L)).getStatusCode());

        CreateProjectRequest request = new CreateProjectRequest();
        request.setProjectTitle("Test");
        request.setProjectDescription("Test");
        request.setProjectOwnerId(404L);
        when(developerRepository.findById(404L)).thenReturn(Optional.empty());
        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class,
                        () -> service.createProject(request)).getStatusCode());
    }
}
