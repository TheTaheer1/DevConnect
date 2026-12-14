package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.model.Skill;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(DeveloperResponseDTO::from).toList();
    }

    @Override
    public Optional<DeveloperResponseDTO> getDeveloperById(Long id) {
        return developerRepository.findById(id).map(DeveloperResponseDTO::from);
    }

    @Override
    public List<DeveloperResponseDTO> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequest request) {
        Developer developer = new Developer();
        applyCreateFields(developer, request);
        validateDuplicate(developer.getEmail(), developer.getPhoneNumber(), null);
        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long id, UpdateDeveloperRequestDTO request) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));

        validateDuplicate(request.getEmail(), request.getPhoneNumber(), id);
        developer.setName(required(request.getName(), "name"));
        developer.setEmail(required(request.getEmail(), "email"));
        developer.setPhoneNumber(required(request.getPhoneNumber(), "phoneNumber"));
        developer.setBio(required(request.getBio(), "bio"));
        developer.setCity(request.getCity());
        developer.setSkills(resolveSkills(request.getSkills()));
        developer.setYearsOfExperience(request.getYearsOfExperience() == null
                ? null : request.getYearsOfExperience().doubleValue());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));

        validateDuplicate(request.getEmail(), request.getPhoneNumber(), id);
        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) developer.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) developer.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getCity() != null) developer.setCity(request.getCity());
        if (request.getSkills() != null) developer.setSkills(resolveSkills(request.getSkills()));
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience().doubleValue());
        }
        if (request.getGithubUrl() != null) developer.setGithubInURL(request.getGithubUrl());
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(request.getLinkedInUrl());
        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    private void applyCreateFields(Developer developer, CreateDeveloperRequest request) {
        developer.setName(required(request.getName(), "name"));
        developer.setEmail(required(request.getEmail(), "email"));
        developer.setPhoneNumber(required(request.getPhoneNumber(), "phoneNumber"));
        developer.setBio(required(request.getBio(), "bio"));
        developer.setCity(request.getCity());
        developer.setSkills(resolveSkills(request.getSkills()));
        developer.setYearsOfExperience(request.getYearsOfExperience() == null
                ? null : request.getYearsOfExperience().doubleValue());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
    }

    private void validateDuplicate(String email, String phoneNumber, Long excludedId) {
        if (developerRepository.contactInUse(email, phoneNumber, excludedId)) {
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

    private List<Skill> resolveSkills(List<String> skills) {
        if (skills == null || skills.isEmpty()) {
            return List.of();
        }
        List<String> names = skills.stream().map(name -> required(name, "skill").trim())
                .distinct().sorted().toList();
        for (String name : names) {
            if (name.length() > 255) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill name exceeds 255 characters");
            }
            skillRepository.insertIfMissing(name);
        }
        return skillRepository.findByNameIn(names);
    }

    @Transactional
    public Developer createDeveloper(Developer developer) {
        validateDuplicate(developer.getEmail(), developer.getPhoneNumber(), null);
        return developerRepository.save(developer);
    }

    @Transactional
    public Developer updateDeveloperName(Long id, String name) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
        developer.setName(name);
        return developerRepository.save(developer);
    }

    @Transactional
    public Developer updateDeveloperEmail(Long id, String email) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
        validateDuplicate(email, null, id);
        developer.setEmail(email);
        return developerRepository.save(developer);
    }
}
