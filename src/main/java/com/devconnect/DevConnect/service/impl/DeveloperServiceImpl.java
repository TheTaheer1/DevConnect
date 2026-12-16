package com.devconnect.DevConnect.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        return developerRepository.findById(id).map(this::toResponse);
    }

    @Override
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        Developer developer = new Developer();
        applyCreateFields(developer, request);
        validateDuplicate(developer, null);
        return toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest request) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));

        developer.setName(required(request.getName(), "name"));
        developer.setEmail(required(request.getEmail(), "email"));
        developer.setPhoneNumber(required(request.getPhoneNumber(), "phoneNumber"));
        developer.setBio(required(request.getBio(), "bio"));
        developer.setCity(request.getCity());
        developer.setSkills(request.getSkills());
        developer.setYearsOfExperience(request.getYearsOfExperience() == null
                ? null : request.getYearsOfExperience().doubleValue());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        validateDuplicate(developer, id);
        return toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));

        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) developer.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) developer.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getCity() != null) developer.setCity(request.getCity());
        if (request.getSkills() != null) developer.setSkills(request.getSkills());
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience().doubleValue());
        }
        if (request.getGithubUrl() != null) developer.setGithubInURL(request.getGithubUrl());
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(request.getLinkedInUrl());
        validateDuplicate(developer, id);
        return toResponse(developerRepository.save(developer));
    }

    private void applyCreateFields(Developer developer, CreateDeveloperRequest request) {
        developer.setName(required(request.getName(), "name"));
        developer.setEmail(required(request.getEmail(), "email"));
        developer.setPhoneNumber(required(request.getPhoneNumber(), "phoneNumber"));
        developer.setBio(required(request.getBio(), "bio"));
        developer.setCity(request.getCity());
        developer.setSkills(request.getSkills());
        developer.setYearsOfExperience(request.getYearsOfExperience() == null
                ? null : request.getYearsOfExperience().doubleValue());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
    }

    private void validateDuplicate(Developer developer, Long excludedId) {
        Optional<Developer> duplicate = developerRepository.findByEmailOrPhoneNumber(
                developer.getEmail(), developer.getPhoneNumber());
        if (duplicate.isPresent()
                && (excludedId == null || !duplicate.get().getId().equals(excludedId))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Email or phone number is already in use");
        }
    }

    private String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        }
        return value;
    }

    public DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setSkills(developer.getSkills());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public Developer createDeveloper(Developer developer) {
        validateDuplicate(developer, null);
        return developerRepository.save(developer);
    }

    public Developer updateDeveloperName(Long id, String name) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
        developer.setName(name);
        return developerRepository.save(developer);
    }

    public Developer updateDeveloperEmail(Long id, String email) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
        developer.setEmail(email);
        validateDuplicate(developer, id);
        return developerRepository.save(developer);
    }
}
