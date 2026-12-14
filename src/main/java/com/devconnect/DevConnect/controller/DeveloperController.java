package com.devconnect.DevConnect.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.service.DeveloperService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping
    public ResponseEntity<List<DeveloperResponseDTO>> getAllDevelopers() {
        return ResponseEntity.ok(developerService.getAllDevelopers());
    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopersBySkill(
            @RequestParam String skill) {
        return ResponseEntity.ok(developerService.getDeveloperBySkill(skill));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperById(@PathVariable Long id) {
        return developerService.getDeveloperById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> createDeveloper(
            @Valid @RequestBody CreateDeveloperRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(developerService.createDeveloper(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(
            @PathVariable Long id, @Valid @RequestBody UpdateDeveloperRequestDTO request) {
        return ResponseEntity.ok(developerService.replaceDeveloper(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(
            @PathVariable Long id, @Valid @RequestBody PatchDeveloperRequest request) {
        return ResponseEntity.ok(developerService.updateDeveloper(id, request));
    }
}
