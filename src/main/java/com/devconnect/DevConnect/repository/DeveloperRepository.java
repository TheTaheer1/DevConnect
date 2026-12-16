package com.devconnect.DevConnect.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.devconnect.DevConnect.model.Developer;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer,Long> {


    @Query(value = "SELECT * FROM developers WHERE email = :email", nativeQuery = true)
    Optional<Developer> findByEmail(@Param("email") String email);


    @Query(value = "SELECT * FROM developers WHERE phone_number = :phoneNumber", nativeQuery = true)
    Optional<Developer> findByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    @Query("SELECT d FROM Developer d WHERE d.email = :email OR d.phoneNumber = :phoneNumber")
    Optional<Developer> findByEmailOrPhoneNumber(@Param("email") String email,
                                                 @Param("phoneNumber") String phoneNumber);


    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills skill "
            + "WHERE LOWER(skill) = LOWER(:skill)")
    List<Developer> getDeveloperBySkill(@Param("skill") String skill);


}