package com.NewProject.websie.repository;

import com.NewProject.websie.model.QuestionSet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuestionSetRepository extends JpaRepository<QuestionSet, Long> {

    // Find by teacher
    List<QuestionSet> findByTeacherGmail(String teacherGmail);

    // Find by department
    List<QuestionSet> findByDepartment(String department);

    // Find by status
    List<QuestionSet> findByStatus(String status);

    // Find by department and status (for HOD dashboard)
    List<QuestionSet> findByDepartmentAndStatus(String department, String status);

    // Find by teacher and status
    List<QuestionSet> findByTeacherGmailAndStatus(String teacherGmail, String status);

    // Custom query to get pending papers count for a department
    @Query("SELECT COUNT(q) FROM QuestionSet q WHERE q.department = :dept AND q.status = 'PENDING'")
    long countPendingByDepartment(@Param("dept") String department);

    // Find papers with feedback
    @Query("SELECT q FROM QuestionSet q WHERE q.hodFeedback IS NOT NULL")
    List<QuestionSet> findWithFeedback();

    // Find papers by teacher with feedback
    List<QuestionSet> findByTeacherGmailAndHodFeedbackIsNotNull(String teacherGmail);
}