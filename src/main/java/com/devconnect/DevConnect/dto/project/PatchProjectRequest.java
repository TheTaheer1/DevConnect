package com.devconnect.DevConnect.dto.project;

import java.util.List;

// Explicit JSON null values are ignored by the service and leave the field unchanged.
public class PatchProjectRequest {
    private String projectTitle;
    private String projectDescription;
    private Long projectOwnerId;
    private List<String> skills;
    private String gitHubUrl;
    private List<Long> memberIds;

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    public String getProjectDescription() { return projectDescription; }
    public void setProjectDescription(String projectDescription) { this.projectDescription = projectDescription; }
    public Long getProjectOwnerId() { return projectOwnerId; }
    public void setProjectOwnerId(Long projectOwnerId) { this.projectOwnerId = projectOwnerId; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
    public String getGitHubUrl() { return gitHubUrl; }
    public void setGitHubUrl(String gitHubUrl) { this.gitHubUrl = gitHubUrl; }
    public List<Long> getMemberIds() { return memberIds; }
    public void setMemberIds(List<Long> memberIds) { this.memberIds = memberIds; }
}
