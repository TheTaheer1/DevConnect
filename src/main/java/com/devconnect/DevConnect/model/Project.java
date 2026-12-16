package com.devconnect.DevConnect.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long projectId;

    @Column(name = "project_title",
            nullable = false)
    private String projectTitle;

    @Column(name = "project_description",
            nullable = false)
    private String projectDescription;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "project_skills",
            joinColumns = @JoinColumn(name = "projectId"))
    private List<String> skills = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Developer projectOwner;

    @Column(name = "created_at")
    private LocalDateTime projectCreatedAt;

    @Column(name = "github_url")
    private String gitHubUrl;

    @OneToMany(mappedBy = "project", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProjectMember> members = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "project_tech_stack",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private List<Skill> techStack = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.projectCreatedAt = LocalDateTime.now();
    }

    public Project() {}


    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills == null ? new ArrayList<>() : new ArrayList<>(skills);
    }

    public Long getProjectOwnerId() {
        return projectOwner == null ? null : projectOwner.getId();
    }

    public void setProjectOwnerId(Long projectOwnerId) {
        if (projectOwnerId == null) {
            this.projectOwner = null;
        } else {
            Developer owner = new Developer();
            owner.setId(projectOwnerId);
            this.projectOwner = owner;
        }
    }

    public Developer getProjectOwner() {
        return projectOwner;
    }

    public void setProjectOwner(Developer projectOwner) {
        this.projectOwner = projectOwner;
    }

    public LocalDateTime getProjectCreatedAt() {
        return projectCreatedAt;
    }

    public void setProjectCreatedAt(LocalDateTime projectCreatedAt) {
        this.projectCreatedAt = projectCreatedAt;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public List<Long> getMemberIds() {
        return members.stream()
                .map(ProjectMember::getDeveloper)
                .map(developer -> developer == null ? null : developer.getId())
                .toList();
    }

    public void setMemberIds(List<Long> memberIds) {
        this.members.clear();
        if (memberIds == null) {
            return;
        }
        for (Long memberId : memberIds) {
            if (memberId == null) {
                continue;
            }
            Developer developer = new Developer();
            developer.setId(memberId);
            ProjectMember member = new ProjectMember();
            member.setDeveloper(developer);
            member.setProject(this);
            member.setRole(ProjectMemberRole.MEMBER);
            this.members.add(member);
        }
    }

    public List<ProjectMember> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMember> members) {
        this.members = members == null ? new ArrayList<>() : members;
        this.members.forEach(member -> member.setProject(this));
    }

    public List<Skill> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<Skill> techStack) {
        this.techStack = techStack == null ? new ArrayList<>() : techStack;
    }
}