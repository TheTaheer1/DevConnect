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
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.impl.DeveloperServiceImpl;

class DeveloperServiceImplTest {

    @Test
    void createsAndMapsDeveloperDto() {
        DeveloperRepository repository = mock(DeveloperRepository.class);
        DeveloperServiceImpl service = new DeveloperServiceImpl(repository);
        CreateDeveloperRequest request = new CreateDeveloperRequest();
        request.setName("Riya");
        request.setEmail("riya@example.com");
        request.setPhoneNumber("+91-9876543210");
        request.setBio("Java developer");
        request.setSkills(List.of("Java"));
        request.setYearsOfExperience(3);

        when(repository.findByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber()))
                .thenReturn(Optional.empty());
        when(repository.save(any(Developer.class))).thenAnswer(invocation -> {
            Developer developer = invocation.getArgument(0);
            developer.setId(1L);
            return developer;
        });

        var created = service.createDeveloper(request);
        assertEquals(1L, created.getId());
        assertEquals("Riya", created.getName());
        assertEquals(List.of("Java"), created.getSkills());
    }

    @Test
    void replacesAndPartiallyUpdatesDeveloper() {
        DeveloperRepository repository = mock(DeveloperRepository.class);
        DeveloperServiceImpl service = new DeveloperServiceImpl(repository);
        Developer developer = new Developer("Riya", "riya@example.com", "+91-9876543210");
        developer.setId(1L);
        developer.setBio("Original");
        developer.setCity("Pune");

        when(repository.findById(1L)).thenReturn(Optional.of(developer));
        when(repository.findByEmailOrPhoneNumber("riya@example.com", "+91-9876543210"))
                .thenReturn(Optional.of(developer));
        when(repository.save(any(Developer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateDeveloperRequest put = new UpdateDeveloperRequest();
        put.setName("Riya Sharma");
        put.setEmail("riya@example.com");
        put.setPhoneNumber("+91-9876543210");
        put.setBio("Updated");
        put.setCity("Mumbai");
        var replaced = service.replaceDeveloper(1L, put);
        assertEquals("Riya Sharma", replaced.getName());
        assertEquals("Mumbai", replaced.getCity());

        PatchDeveloperRequest patch = new PatchDeveloperRequest();
        patch.setBio("Patched");
        patch.setCity(null);
        var updated = service.updateDeveloper(1L, patch);
        assertEquals("Patched", updated.getBio());
        assertEquals("Mumbai", updated.getCity());
    }

    @Test
    void returnsEmptyForUnknownIdAndConflictForDuplicateContact() {
        DeveloperRepository repository = mock(DeveloperRepository.class);
        DeveloperServiceImpl service = new DeveloperServiceImpl(repository);
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertTrue(service.getDeveloperById(99L).isEmpty());

        Developer existing = new Developer("Existing", "same@example.com", "+91-1111111111");
        existing.setId(1L);
        CreateDeveloperRequest request = new CreateDeveloperRequest();
        request.setName("Duplicate");
        request.setEmail("same@example.com");
        request.setPhoneNumber("+91-2222222222");
        request.setBio("Bio");
        when(repository.findByEmailOrPhoneNumber("same@example.com", "+91-2222222222"))
                .thenReturn(Optional.of(existing));

        assertEquals(HttpStatus.CONFLICT,
                assertThrows(ResponseStatusException.class,
                        () -> service.createDeveloper(request)).getStatusCode());
    }
}
