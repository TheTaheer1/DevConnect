package com.devconnect.DevConnect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.impl.DeveloperServiceImpl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;

class DeveloperServiceImplTest {
    private final SkillRepository skills = mock(SkillRepository.class);

    @Test
    void createsAndMapsDeveloperDto() {
        DeveloperRepository repository = mock(DeveloperRepository.class);
        DeveloperServiceImpl service = new DeveloperServiceImpl(repository, skills);
        CreateDeveloperRequest request = new CreateDeveloperRequest();
        request.setName("Riya");
        request.setEmail("riya@example.com");
        request.setPhoneNumber("+91-9876543210");
        request.setBio("Java developer");
        request.setSkills(List.of("Java", " Java "));
        Skill java = new Skill();
        java.setName("Java");
        when(skills.findByNameIn(List.of("Java"))).thenReturn(List.of(java));
        request.setYearsOfExperience(3);

        when(repository.save(any(Developer.class))).thenAnswer(invocation -> {
            Developer developer = invocation.getArgument(0);
            developer.setId(1L);
            return developer;
        });

        var created = service.createDeveloper(request);
        assertEquals(1L, created.getDeveloperId());
        assertEquals("Riya", created.getDeveloperName());
        assertEquals(List.of("Java"), created.getSkills());
    }

    @Test
    void replacesAndPartiallyUpdatesDeveloper() {
        DeveloperRepository repository = mock(DeveloperRepository.class);
        DeveloperServiceImpl service = new DeveloperServiceImpl(repository, skills);
        Developer developer = new Developer("Riya", "riya@example.com", "+91-9876543210");
        developer.setId(1L);
        developer.setBio("Original");
        developer.setCity("Pune");

        when(repository.findById(1L)).thenReturn(Optional.of(developer));
        when(repository.save(any(Developer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateDeveloperRequestDTO put = new UpdateDeveloperRequestDTO();
        put.setName("Riya Sharma");
        put.setEmail("riya@example.com");
        put.setPhoneNumber("+91-9876543210");
        put.setBio("Updated");
        put.setCity("Mumbai");
        var replaced = service.replaceDeveloper(1L, put);
        assertEquals("Riya Sharma", replaced.getDeveloperName());
        assertEquals("Mumbai", replaced.getCity());

        PatchDeveloperRequest patch = new PatchDeveloperRequest();
        patch.setBio("Patched");
        patch.setCity(null);
        var updated = service.updateDeveloper(1L, patch);
        assertEquals("Patched", updated.getBio());
        assertEquals("Mumbai", updated.getCity());
    }

    @Test
    void rejectsConflictingUpdatesBeforeChangingTheStoredDeveloper() {
        DeveloperRepository repository = mock(DeveloperRepository.class);
        DeveloperServiceImpl service = new DeveloperServiceImpl(repository, skills);
        Developer original = new Developer("Riya", "riya@example.com", "+91-1111111111");
        original.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(original));
        when(repository.contactInUse("other@example.com", original.getPhoneNumber(), 1L)).thenReturn(true);
        when(repository.contactInUse(null, "+91-2222222222", 1L)).thenReturn(true);

        UpdateDeveloperRequestDTO put = new UpdateDeveloperRequestDTO();
        put.setName("Replacement");
        put.setBio("Developer");
        put.setEmail("other@example.com");
        put.setPhoneNumber(original.getPhoneNumber());
        PatchDeveloperRequest patch = new PatchDeveloperRequest();
        patch.setPhoneNumber("+91-2222222222");

        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> service.replaceDeveloper(1L, put)).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> service.updateDeveloper(1L, patch)).getStatusCode());
        assertEquals("riya@example.com", original.getEmail());
        assertEquals("+91-1111111111", original.getPhoneNumber());
    }

    @Test
    void returnsEmptyForUnknownIdAndConflictForDuplicateContact() {
        DeveloperRepository repository = mock(DeveloperRepository.class);
        DeveloperServiceImpl service = new DeveloperServiceImpl(repository, skills);
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertTrue(service.getDeveloperById(99L).isEmpty());

        CreateDeveloperRequest request = new CreateDeveloperRequest();
        request.setName("Duplicate");
        request.setEmail("same@example.com");
        request.setPhoneNumber("+91-2222222222");
        request.setBio("Bio");
        when(repository.contactInUse("same@example.com", "+91-2222222222", null)).thenReturn(true);

        assertEquals(HttpStatus.CONFLICT,
                assertThrows(ResponseStatusException.class,
                        () -> service.createDeveloper(request)).getStatusCode());
    }
}
