package com.devconnect.DevConnect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.service.impl.DeveloperServiceImpl;

class DeveloperServiceImplTest {

    @Test
    void createsDeveloperAndPreservesProvidedSkills() {
        DeveloperServiceImpl service = new DeveloperServiceImpl();
        Developer developer = new Developer("Riya", "riya@example.com", "123");
        developer.setSkills(List.of("Java"));

        Developer created = service.createDeveloper(developer);

        assertEquals(1L, created.getId());
        assertEquals(List.of("Java"), created.getSkills());
        assertEquals(created, service.getDeveloperById(created.getId()));
    }

    @Test
    void searchesBySkillAndReturnsNotFoundForUnknownIds() {
        DeveloperServiceImpl service = new DeveloperServiceImpl();
        Developer developer = new Developer("Riya", "java@example.com", "123");
        developer.setSkills(List.of("Java"));
        service.createDeveloper(developer);

        assertEquals(List.of(developer), service.getDeveloperBySkill("Java"));
        assertTrue(service.getDeveloperBySkill("Python").isEmpty());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.getDeveloperById(99L)).getStatusCode());
    }

    @Test
    void patchChangesOnlySuppliedFieldsAndAllowsClearingNullableValues() {
        DeveloperServiceImpl service = new DeveloperServiceImpl();
        Developer developer = new Developer("Riya", "riya@example.com", "123");
        developer.setSkills(List.of("Java"));
        service.createDeveloper(developer);
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", "Riya Sharma");
        updates.put("bio", null);

        Developer updated = service.updateDeveloper(developer.getId(), updates);

        assertEquals("Riya Sharma", updated.getName());
        assertEquals("riya@example.com", updated.getEmail());
        assertEquals(List.of("Java"), updated.getSkills());
        assertNull(updated.getBio());
    }

    @Test
    void rejectsDuplicateContactInfoAndInvalidPatchWithoutPartialChanges() {
        DeveloperServiceImpl service = new DeveloperServiceImpl();
        Developer first = service.createDeveloper(new Developer("First", "first@example.com", "111"));
        service.createDeveloper(new Developer("Second", "second@example.com", "222"));

        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> service.createDeveloper(new Developer("Duplicate", "first@example.com", "333")))
                .getStatusCode());

        Map<String, Object> invalidUpdates = new HashMap<>();
        invalidUpdates.put("name", "Changed");
        invalidUpdates.put("email", "second@example.com");
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> service.updateDeveloper(first.getId(), invalidUpdates)).getStatusCode());
        assertEquals("First", service.getDeveloperById(first.getId()).getName());
    }

    @Test
    void nameAndEmailHelpersUpdateExistingDeveloper() {
        DeveloperServiceImpl service = new DeveloperServiceImpl();
        Developer developer = service.createDeveloper(new Developer("Riya", "riya@example.com", "123"));

        service.updateDeveloperName(developer.getId(), "Riya Sharma");
        service.updateDeveloperEmail(developer.getId(), "riya.sharma@example.com");

        assertEquals("Riya Sharma", developer.getName());
        assertEquals("riya.sharma@example.com", developer.getEmail());
    }
}
