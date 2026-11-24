package com.devconnect.DevConnect.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.service.DeveloperService;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private static final Set<String> PATCHABLE_FIELDS = Set.of(
            "name", "phoneNumber", "email", "bio", "city",
            "skills", "linkedInURL", "githubInURL", "yearsOfExperience");

    private final Map<Long, Developer> developerStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @Override
    public List<Developer> getAllDevelopers() {
        return new ArrayList<>(developerStore.values());
    }

    @Override
    public Developer getDeveloperById(Long id) {
        Developer developer = developerStore.get(id);
        if (developer == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        return developer;
    }

    @Override
    public List<Developer> getDeveloperBySkill(String skill) {
        List<Developer> developersWithSkill = new ArrayList<>();
        for (Developer developer : developerStore.values()) {
            if (developer.getSkills().contains(skill)) {
                developersWithSkill.add(developer);
            }
        }
        return developersWithSkill;
    }

    @Override
    public synchronized Developer createDeveloper(Developer developer) {
        ensureContactInfoIsUnique(developer, null);
        developer.setId(idCounter.getAndIncrement());
        developerStore.put(developer.getId(), developer);
        return developer;
    }

    @Override
    public synchronized Developer replaceDeveloper(Long id, Developer developer) {
        getDeveloperById(id);
        ensureContactInfoIsUnique(developer, id);
        developer.setId(id);
        developerStore.put(id, developer);
        return developer;
    }

    @Override
    public synchronized Developer updateDeveloper(Long id, Map<String, Object> updates) {
        if (updates == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Update body must be an object");
        }
        for (String field : updates.keySet()) {
            if (!PATCHABLE_FIELDS.contains(field)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown field: " + field);
            }
        }

        Developer developer = getDeveloperById(id);
        validatePatch(updates, id);
        updateString(updates, "name", developer::setName);
        updateString(updates, "phoneNumber", developer::setPhoneNumber);
        updateString(updates, "email", developer::setEmail);
        updateString(updates, "bio", developer::setBio);
        updateString(updates, "city", developer::setCity);
        updateString(updates, "linkedInURL", developer::setLinkedInURL);
        updateString(updates, "githubInURL", developer::setGithubInURL);

        if (updates.containsKey("skills")) {
            Object value = updates.get("skills");
            List<String> skills = new ArrayList<>();
            if (value instanceof List<?> values) {
                for (Object skill : values) {
                    skills.add((String) skill);
                }
            }
            developer.setSkills(skills);
        }

        if (updates.containsKey("yearsOfExperience")) {
            Object value = updates.get("yearsOfExperience");
            developer.setYearsOfExperience(value == null ? null : ((Number) value).doubleValue());
        }
        return developer;
    }

    @Override
    public Developer updateDeveloperName(Long id, String name) {
        return updateDeveloper(id, Collections.singletonMap("name", name));
    }

    @Override
    public Developer updateDeveloperEmail(Long id, String email) {
        return updateDeveloper(id, Collections.singletonMap("email", email));
    }

    private void validatePatch(Map<String, Object> updates, Long id) {
        for (String field : List.of("name", "phoneNumber", "email", "bio", "city", "linkedInURL", "githubInURL")) {
            Object value = updates.get(field);
            if (value != null && !(value instanceof String)) {
                throw badFieldType(field, "a string or null");
            }
        }
        if (updates.containsKey("email")) {
            ensureEmailIsUnique((String) updates.get("email"), id);
        }
        if (updates.containsKey("phoneNumber")) {
            ensurePhoneIsUnique((String) updates.get("phoneNumber"), id);
        }

        if (updates.containsKey("skills")) {
            Object value = updates.get("skills");
            if (value != null && !(value instanceof List<?>)) {
                throw badFieldType("skills", "an array of strings or null");
            }
            if (value instanceof List<?> values
                    && values.stream().anyMatch(skill -> !(skill instanceof String))) {
                throw badFieldType("skills", "an array of strings or null");
            }
        }
        Object experience = updates.get("yearsOfExperience");
        if (experience != null && !(experience instanceof Number)) {
            throw badFieldType("yearsOfExperience", "a number or null");
        }
    }

    private void updateString(Map<String, Object> updates, String field, Consumer<String> setter) {
        if (!updates.containsKey(field)) {
            return;
        }
        Object value = updates.get(field);
        if (value != null && !(value instanceof String)) {
            throw badFieldType(field, "a string or null");
        }
        setter.accept((String) value);
    }

    private void ensureContactInfoIsUnique(Developer developer, Long excludedId) {
        ensureEmailIsUnique(developer.getEmail(), excludedId);
        ensurePhoneIsUnique(developer.getPhoneNumber(), excludedId);
    }

    private void ensureEmailIsUnique(String email, Long excludedId) {
        if (email == null) {
            return;
        }
        boolean alreadyUsed = developerStore.values().stream()
                .anyMatch(existing -> !existing.getId().equals(excludedId)
                        && email.equals(existing.getEmail()));
        if (alreadyUsed) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use");
        }
    }

    private void ensurePhoneIsUnique(String phoneNumber, Long excludedId) {
        if (phoneNumber == null) {
            return;
        }
        boolean alreadyUsed = developerStore.values().stream()
                .anyMatch(existing -> !existing.getId().equals(excludedId)
                        && phoneNumber.equals(existing.getPhoneNumber()));
        if (alreadyUsed) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number is already in use");
        }
    }

    private ResponseStatusException badFieldType(String field, String expected) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must be " + expected);
    }
}
