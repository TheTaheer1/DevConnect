package com.devconnect.DevConnect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.impl.DeveloperServiceImpl;

class DeveloperServiceImplTest {

    @Test
    void createsDeveloperAndPreservesProvidedSkills() {
        DeveloperRepository repository = mock(DeveloperRepository.class);
        DeveloperServiceImpl service = new DeveloperServiceImpl(repository);
        Developer developer = new Developer("Riya", "riya@example.com", "123");
        developer.addSkill("Java");
        when(repository.findByEmail("riya@example.com")).thenReturn(Optional.empty());
        when(repository.findByPhoneNumber("123")).thenReturn(Optional.empty());
        when(repository.save(any(Developer.class))).thenAnswer(invocation -> {
            Developer saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        Developer created = service.createDeveloper(developer);

        assertEquals(1L, created.getId());
        assertEquals(List.of("Java"), created.getSkills());
        when(repository.findById(created.getId())).thenReturn(Optional.of(created));
        assertEquals(Optional.of(created), service.getDeveloperById(created.getId()));
    }

    @Test
    void searchesBySkillAndReturnsEmptyOptionalForUnknownIds() {
        DeveloperRepository repository = mock(DeveloperRepository.class);
        DeveloperServiceImpl service = new DeveloperServiceImpl(repository);
        Developer developer = new Developer("Riya", "java@example.com", "123");
        developer.addSkill("Java");
        developer.setId(1L);
        when(repository.getDeveloperBySkill("Java")).thenReturn(List.of(developer));
        when(repository.getDeveloperBySkill("Python")).thenReturn(List.of());
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertEquals(List.of(developer), service.getDeveloperBySkill("Java"));
        assertTrue(service.getDeveloperBySkill("Python").isEmpty());
        assertTrue(service.getDeveloperById(99L).isEmpty());
    }

    @Test
    void getsAllDevelopersFromRepository() {
        DeveloperRepository repository = mock(DeveloperRepository.class);
        DeveloperServiceImpl service = new DeveloperServiceImpl(repository);
        Developer developer = new Developer("Riya", "riya@example.com", "123");
        when(repository.findAll()).thenReturn(List.of(developer));

        assertEquals(List.of(developer), service.getAllDevelopers());
    }

    @Test
    void returnsNullWhenCreatingDeveloperWithDuplicateContactInfo() {
        DeveloperRepository repository = mock(DeveloperRepository.class);
        DeveloperServiceImpl service = new DeveloperServiceImpl(repository);
        Developer first = new Developer("First", "first@example.com", "111");
        first.setId(1L);
        when(repository.findByEmail("first@example.com")).thenReturn(Optional.of(first));

        assertNull(service.createDeveloper(new Developer("Duplicate", "first@example.com", "333")));
    }

    @Test
    void nameAndEmailHelpersUpdateExistingDeveloper() {
        DeveloperRepository repository = mock(DeveloperRepository.class);
        DeveloperServiceImpl service = new DeveloperServiceImpl(repository);
        Developer developer = new Developer("Riya", "riya@example.com", "123");
        developer.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(developer));
        when(repository.findByEmail("riya.sharma@example.com")).thenReturn(Optional.empty());
        when(repository.save(any(Developer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.updateDeveloperName(developer.getId(), "Riya Sharma");
        service.updateDeveloperEmail(developer.getId(), "riya.sharma@example.com");

        assertEquals("Riya Sharma", developer.getName());
        assertEquals("riya.sharma@example.com", developer.getEmail());
    }
}
