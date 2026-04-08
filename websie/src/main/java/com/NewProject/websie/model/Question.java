package com.NewProject.websie.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "questions")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String text;
    private int mark;
    private String title; // New field for paper title
    private String teacherGmail; // To track which teacher created it
    private String department; // Department of the teacher
    private LocalDateTime createdAt;
    private String status; // PENDING, APPROVED, REJECTED
    private String hodFeedback;

    public Question() {}

    public Question(String text, int mark, String title, String teacherGmail, String department) {
        this.text = text;
        this.mark = mark;
        this.title = title;
        this.teacherGmail = teacherGmail;
        this.department = department;
        this.createdAt = LocalDateTime.now();
        this.status = "PENDING";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public int getMark() { return mark; }
    public void setMark(int mark) { this.mark = mark; }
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
}