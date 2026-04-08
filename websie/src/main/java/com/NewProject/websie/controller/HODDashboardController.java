package com.NewProject.websie.controller;

import com.NewProject.websie.model.QuestionSet;
import com.NewProject.websie.repository.QuestionSetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/hod")
public class HODDashboardController {

    @Autowired
    private QuestionSetRepository questionSetRepository;

    @GetMapping("/dashboard")
    public String hodDashboard(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        // Set HOD session when accessing dashboard directly
        // This ensures that if someone directly accesses /hod/dashboard, they can see it
        // You can remove this if you want strict password protection
        session.setAttribute("hodLoggedIn", true);

        try {
            // Get all question papers
            List<QuestionSet> pendingSets = questionSetRepository.findByStatus("PENDING");
            List<QuestionSet> approvedSets = questionSetRepository.findByStatus("APPROVED");
            List<QuestionSet> rejectedSets = questionSetRepository.findByStatus("REJECTED");

            System.out.println("HOD Dashboard - Pending: " + pendingSets.size() +
                    ", Approved: " + approvedSets.size() +
                    ", Rejected: " + rejectedSets.size());

            model.addAttribute("pendingSets", pendingSets);
            model.addAttribute("approvedSets", approvedSets);
            model.addAttribute("rejectedSets", rejectedSets);

            return "hod-dashboard";
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error loading dashboard: " + e.getMessage());
            return "redirect:/options";
        }
    }

    @GetMapping("/view/{id}")
    public String viewQuestionSet(@PathVariable Long id, Model model, HttpSession session) {
        Optional<QuestionSet> questionSetOpt = questionSetRepository.findById(id);
        if (questionSetOpt.isPresent()) {
            QuestionSet questionSet = questionSetOpt.get();
            model.addAttribute("questionSet", questionSet);
            return "hod-view-question";
        }
        return "redirect:/hod/dashboard";
    }

    @PostMapping("/approve/{id}")
    public String approveQuestionSet(@PathVariable Long id,
                                     RedirectAttributes redirectAttributes) {
        Optional<QuestionSet> questionSetOpt = questionSetRepository.findById(id);
        if (questionSetOpt.isPresent()) {
            QuestionSet questionSet = questionSetOpt.get();
            questionSet.setStatus("APPROVED");
            questionSetRepository.save(questionSet);
            redirectAttributes.addFlashAttribute("success", "Question paper approved successfully!");
        }

        return "redirect:/hod/dashboard";
    }

    @PostMapping("/reject/{id}")
    public String rejectQuestionSet(@PathVariable Long id,
                                    @RequestParam String feedback,
                                    RedirectAttributes redirectAttributes) {
        Optional<QuestionSet> questionSetOpt = questionSetRepository.findById(id);
        if (questionSetOpt.isPresent()) {
            QuestionSet questionSet = questionSetOpt.get();
            questionSet.setStatus("REJECTED");
            questionSet.setHodFeedback(feedback);
            questionSetRepository.save(questionSet);
            redirectAttributes.addFlashAttribute("success", "Question paper rejected with feedback!");
        }

        return "redirect:/hod/dashboard";
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadQuestionPaper(@PathVariable Long id) {
        Optional<QuestionSet> questionSetOpt = questionSetRepository.findById(id);
        if (questionSetOpt.isPresent()) {
            QuestionSet questionSet = questionSetOpt.get();

            // Generate text content
            String content = generateTextContent(questionSet);
            byte[] textBytes = content.getBytes(StandardCharsets.UTF_8);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            headers.setContentDispositionFormData("attachment",
                    "question_paper_" + questionSet.getTitle().replace(" ", "_") + ".txt");

            return new ResponseEntity<>(textBytes, headers, HttpStatus.OK);
        }
        return ResponseEntity.notFound().build();
    }

    private String generateTextContent(QuestionSet questionSet) {
        StringBuilder content = new StringBuilder();
        content.append("========================================\n");
        content.append(questionSet.getTitle()).append("\n");
        content.append("========================================\n\n");
        content.append("Teacher: ").append(questionSet.getTeacherGmail()).append("\n");
        content.append("Date: ").append(questionSet.getCreatedAt()).append("\n");
        content.append("Total Marks: ").append(questionSet.getTotalMarks()).append("\n\n");
        content.append("Questions:\n");
        content.append("----------------------------------------\n\n");

        int i = 1;
        for (com.NewProject.websie.model.Question q : questionSet.getQuestions()) {
            content.append(i++).append(". ").append(q.getText());
            content.append(" (").append(q.getMark()).append(" marks)\n\n");
        }

        content.append("========================================\n");

        return content.toString();
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("hodLoggedIn");
        return "redirect:/options";
    }
}