package com.devconnect.DevConnect.dto.project;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ProjectResponse {
    private Long projectId;
    private String projectTitle;
    private String projectDescription;
    private Long projectOwnerId;
    private List<String> skills = new ArrayList<>();
    private String gitHubUrl;
    private List<Long> memberIds = new ArrayList<>();
    private LocalDateTime projectCreatedAt;

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    public String getProjectDescription() { return projectDescription; }
    public void setProjectDescription(String projectDescription) { this.projectDescription = projectDescription; }
    public Long getProjectOwnerId() { return projectOwnerId; }
    public void setProjectOwnerId(Long projectOwnerId) { this.projectOwnerId = projectOwnerId; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills == null ? new ArrayList<>() : skills; }
    public String getGitHubUrl() { return gitHubUrl; }
    public void setGitHubUrl(String gitHubUrl) { this.gitHubUrl = gitHubUrl; }
    public List<Long> getMemberIds() { return memberIds; }
    public void setMemberIds(List<Long> memberIds) { this.memberIds = memberIds == null ? new ArrayList<>() : memberIds; }
    public LocalDateTime getProjectCreatedAt() { return projectCreatedAt; }
    public void setProjectCreatedAt(LocalDateTime projectCreatedAt) { this.projectCreatedAt = projectCreatedAt; }
}
