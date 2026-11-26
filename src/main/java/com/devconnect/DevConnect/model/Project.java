package com.devconnect.DevConnect.model;

import java.util.ArrayList;
import java.util.List;

public class Project {
    private Long id;
    private String name;
    private String description;
    private List<String> techStack = new ArrayList<>();

    public Project() {
    }

    public Project(Long id, String name, String description, List<String> techStack) {
        this.id = id;
        this.name = name;
        this.description = description;
        setTechStack(techStack);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTechStack() {
        return new ArrayList<>(techStack);
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack == null ? new ArrayList<>() : new ArrayList<>(techStack);
    }
}
