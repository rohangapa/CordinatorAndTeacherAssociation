package com.NewProject.websie.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "question_sets")
public class QuestionSet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String teacherGmail;
    private String department;
    private LocalDateTime createdAt;
    private String status; // PENDING, APPROVED, REJECTED
    private String hodFeedback;
    private int totalMarks;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "question_set_id")
    private List<Question> questions = new ArrayList<>();

    public QuestionSet() {}

    public QuestionSet(String title, String teacherGmail, String department, List<Question> questions) {
        this.title = title;
        this.teacherGmail = teacherGmail;
        this.department = department;
        this.questions = questions;
        this.createdAt = LocalDateTime.now();
        this.status = "PENDING";
        this.totalMarks = questions.stream().mapToInt(Question::getMark).sum();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getTeacherGmail() { return teacherGmail; }
    public void setTeacherGmail(String teacherGmail) { this.teacherGmail = teacherGmail; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getHodFeedback() { return hodFeedback; }
    public void setHodFeedback(String hodFeedback) { this.hodFeedback = hodFeedback; }
    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }
    public int getTotalMarks() { return totalMarks; }
    public void setTotalMarks(int totalMarks) { this.totalMarks = totalMarks; }
}