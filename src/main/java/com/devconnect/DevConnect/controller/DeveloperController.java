package com.devconnect.DevConnect.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DeveloperController {

    @PostMapping("/api/v1/developers/{developerName}")
    public String createDeveloper(@PathVariable String developerName) {
        
        return developerName;
    }

}