package com.NewProject.websie.repository;

import com.NewProject.websie.model.login;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface repo extends JpaRepository<login, Integer> {

    // Change from Optional to List to handle multiple results gracefully
    List<login> findByGmail(String gmail);

    // For cases where you need a single result, use this instead
    @Query("SELECT l FROM login l WHERE l.gmail = :gmail")
    List<login> findUserByEmail(@Param("gmail") String gmail);

    // Method to check existence
    boolean existsByGmail(String gmail);

    // For authentication with both email and password
    Optional<login> findByGmailAndPassword(String gmail, String password);

    // Delete all duplicates for a given email (for cleanup)
    void deleteByGmail(String gmail);
}