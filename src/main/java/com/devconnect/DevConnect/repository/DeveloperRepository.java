package com.devconnect.DevConnect.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.devconnect.DevConnect.model.Developer;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    java.util.Optional<Developer> findByEmail(String email);

}
