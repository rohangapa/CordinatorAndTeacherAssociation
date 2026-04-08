package com.NewProject.websie.repository;

import com.NewProject.websie.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface newAcc extends JpaRepository<User, String> {

    // This returns a List (multiple results possible)
    List<User> findByGmail(String gmail);

    // This returns Optional (expects single result)
    Optional<User> findUserByGmail(String gmail);

    // Custom query to get single result
    @Query("SELECT u FROM User u WHERE u.gmail = :gmail")
    Optional<User> getUserByEmail(@Param("gmail") String gmail);

    // Check if email exists
    boolean existsByGmail(String gmail);

    // Find by role
    List<User> findByRole(String role);

    // Find by department
    List<User> findByDepartment(String department);

    // Custom query
    @Query("SELECT u FROM User u WHERE u.department = :dept AND u.role = :role")
    List<User> findByDepartmentAndRole(@Param("dept") String department, @Param("role") String role);

    // Delete by gmail
    void deleteByGmail(String gmail);
}