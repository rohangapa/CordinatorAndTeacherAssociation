package com.NewProject.websie.controller;

import com.NewProject.websie.model.Question;
import com.NewProject.websie.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class QuestionService {
    @Autowired
    private QuestionRepository repository;

    public List<String> generate(int totalMarks, List<Integer> questionTypes) {
        List<String> generated = new ArrayList<>();
        int remaining = totalMarks;

        // Create a copy and sort it
        List<Integer> sortedTypes = new ArrayList<>(questionTypes);
        Collections.sort(sortedTypes, Collections.reverseOrder());

        for (Integer mark : sortedTypes) {
            List<Question> questions = repository.findByMark(mark);
            for (Question q : questions) {
                if (remaining >= mark) {
                    generated.add(q.getText());
                    remaining -= mark;
                }
                if (remaining <= 0) break;
            }
            if (remaining <= 0) break;
        }

        return generated;
    }

    public List<Question> parseQuestionsFromFile(MultipartFile file, String title, String teacherGmail, String department) {
        List<Question> questions = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                final String currentLine = line.trim(); // Make it effectively final
                if (!currentLine.isEmpty()) {
                    // Parse format: "Question text | Marks"
                    String[] parts = currentLine.split("\\|");
                    if (parts.length == 2) {
                        String questionText = parts[0].trim();
                        try {
                            int marks = Integer.parseInt(parts[1].trim());
                            questions.add(new Question(questionText, marks, title, teacherGmail, department));
                        } catch (NumberFormatException e) {
                            // Skip invalid marks
                            System.err.println("Invalid marks format: " + parts[1]);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return questions;
    }
}