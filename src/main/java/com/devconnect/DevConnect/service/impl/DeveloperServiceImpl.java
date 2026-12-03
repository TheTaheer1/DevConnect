package com.devconnect.DevConnect.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    public List<Developer> getAllDevelopers() {
        return developerRepository.findAll();
    }

    @Override
    public Optional<Developer> getDeveloperById(Long id) {
        return developerRepository.findById(id);
    }

    @Override
    public List<Developer> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill);
    }

    @Override
    public Developer createDeveloper(Developer developer) {

        if(developerRepository.findByEmail(developer.getEmail()).isPresent() ||
        developerRepository.findByPhoneNumber(developer.getPhoneNumber()).isPresent()) {
            return null;
        }

        return developerRepository.save(developer);
    }

    @Override
    public Developer replaceDeveloper(Long id, Developer developer) {
        if(!developerRepository.findById(id).isPresent()) {
            return null;
        }
        developerRepository.deleteById(id);
        developerRepository.save(developer);

        return developer;
    }

    @Override
    public Developer updateDeveloper(Long id, Map<String, Object> updates) {
        if(!developerRepository.findById(id).isPresent()) {
            return new Developer();
        }
        return developerRepository.findById(id).map(developer -> {
            updates.forEach((key, value) -> {
                switch (key) {
                    case "name" -> developer.setName((String) value);
                    case "email" -> developer.setEmail((String) value);
                    case "phoneNumber" -> developer.setPhoneNumber((String) value);
                    case "skills" -> developer.setSkills((List<String>) value);
                    case "bio" -> developer.setBio((String) value);
                    default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid field: " + key);
                }
            });
            return developerRepository.save(developer);
        }).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));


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

        Optional<Developer> existing = developerRepository.findByEmail(email);
        if (existing.isPresent() && !existing.get().getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use");
        }

        developer.setEmail(email);
        return developerRepository.save(developer);
    }

}