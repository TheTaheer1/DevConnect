package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

import java.util.List;
import java.time.LocalDateTime;
import com.devconnect.DevConnect.model.Skill;
import com.fasterxml.jackson.annotation.JsonProperty;

public class DeveloperResponseDTO {

    private Long developerId;
    private String developerName;
    private String developerEmail;
    private String developerPhoneNumber;
    private String bio;
    private String city;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<String> skills;
    private String githubUrl;
    private String linkedInUrl;
    private Double yearsOfExperience;

    public DeveloperResponseDTO() {

    }

    public static DeveloperResponseDTO from(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setDeveloperId(developer.getId());
        dto.setDeveloperName(developer.getName());
        dto.setDeveloperEmail(developer.getEmail());
        dto.setDeveloperPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.city = developer.getCity();
        dto.createdAt = developer.getCreatedAt();
        dto.updatedAt = developer.getUpdatedAt();
        dto.skills = developer.getSkills().stream().map(Skill::getName).sorted().toList();
        dto.setGithubUrl(developer.getGithubInURL());
        dto.setLinkedInUrl(developer.getLinkedInURL());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        return dto;
    }


    public String getCity() { return city; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    @JsonProperty("id")
    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    @JsonProperty("name")
    public String getDeveloperName() {
        return developerName;
    }

    public void setDeveloperName(String developerName) {
        this.developerName = developerName;
    }

    @JsonProperty("email")
    public String getDeveloperEmail() {
        return developerEmail;
    }

    public void setDeveloperEmail(String developerEmail) {
        this.developerEmail = developerEmail;
    }

    @JsonProperty("phoneNumber")
    public String getDeveloperPhoneNumber() {
        return developerPhoneNumber;
    }

    public void setDeveloperPhoneNumber(String developerPhoneNumber) {
        this.developerPhoneNumber = developerPhoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }
}
