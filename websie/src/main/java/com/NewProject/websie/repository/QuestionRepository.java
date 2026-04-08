package com.NewProject.websie.repository;

import com.NewProject.websie.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    // Find by mark
    List<Question> findByMark(int mark);

    // Find by teacher
    List<Question> findByTeacherGmail(String teacherGmail);

    // Find by department
    List<Question> findByDepartment(String department);

    // Find by status
    List<Question> findByStatus(String status);

    // Find by department and status
    List<Question> findByDepartmentAndStatus(String department, String status);

    // Find by title
    List<Question> findByTitleContainingIgnoreCase(String title);

    // Custom query to get questions by mark range
    @Query("SELECT q FROM Question q WHERE q.mark BETWEEN :minMark AND :maxMark")
    List<Question> findByMarkRange(@Param("minMark") int minMark, @Param("maxMark") int maxMark);

    // Get count of questions by mark for a department
    @Query("SELECT q.mark, COUNT(q) FROM Question q WHERE q.department = :dept GROUP BY q.mark")
    List<Object[]> countByMarkForDepartment(@Param("dept") String department);

    // Find questions by teacher and status
    List<Question> findByTeacherGmailAndStatus(String teacherGmail, String status);

    // Search questions by text
    List<Question> findByTextContainingIgnoreCase(String text);
}