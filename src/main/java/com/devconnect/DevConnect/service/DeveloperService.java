package com.devconnect.DevConnect.service;

import java.util.List;
import java.util.Optional;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

public interface DeveloperService {

    /*
    Retrieves all the developer profiles
     */
    List<DeveloperResponseDTO> getAllDevelopers();

    /*
    Retrieves a developer profile by ID
     */
    Optional<DeveloperResponseDTO> getDeveloperById(Long id);

    /*
    Search developers by skill(case-insensitive)
     */
    List<DeveloperResponseDTO> getDeveloperBySkill(String skill);

    /*
    Create a new Developer Profile
     */
    DeveloperResponseDTO createDeveloper(CreateDeveloperRequest createDeveloperRequest);

    /*
    Update the complete Developer Profile
     */
    DeveloperResponseDTO replaceDeveloper(Long id, UpdateDeveloperRequestDTO request);

    /*
    Partially update a developer profile
     */
    DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequest request);



}
