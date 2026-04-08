package com.NewProject.websie.controller;

import com.NewProject.websie.model.QuestionSet;
import com.NewProject.websie.model.User;
import com.NewProject.websie.repository.QuestionSetRepository;
import com.NewProject.websie.repository.newAcc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/teacher")
public class TeacherDashboardController {

    @Autowired
    private QuestionSetRepository questionSetRepository;

    @Autowired
    private newAcc userRepository;

    @GetMapping("/dashboard")
    public String teacherDashboard(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        String userGmail = (String) session.getAttribute("userGmail");
        if (userGmail == null) {
            return "redirect:/login";
        }

        // Fix: Use getUserByEmail instead of findByGmail
        Optional<User> userOpt = userRepository.getUserByEmail(userGmail);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            List<QuestionSet> questionSets = questionSetRepository.findByTeacherGmail(userGmail);

            // Create separate lists for different statuses
            List<QuestionSet> pendingSets = new ArrayList<>();
            List<QuestionSet> approvedSets = new ArrayList<>();
            List<QuestionSet> rejectedSets = new ArrayList<>();

            for (QuestionSet qs : questionSets) {
                switch (qs.getStatus()) {
                    case "PENDING":
                        pendingSets.add(qs);
                        break;
                    case "APPROVED":
                        approvedSets.add(qs);
                        break;
                    case "REJECTED":
                        rejectedSets.add(qs);
                        break;
                }
            }

            model.addAttribute("user", user);
            model.addAttribute("pendingSets", pendingSets);
            model.addAttribute("approvedSets", approvedSets);
            model.addAttribute("rejectedSets", rejectedSets);
            return "teacher-dashboard";
        }

        redirectAttributes.addFlashAttribute("error", "User not found");
        return "redirect:/login";
    }

    @GetMapping("/edit/{id}")
    public String editQuestionSet(@PathVariable Long id, Model model) {
        Optional<QuestionSet> questionSetOpt = questionSetRepository.findById(id);
        if (questionSetOpt.isPresent()) {
            model.addAttribute("questionSet", questionSetOpt.get());
            return "edit-question-set";
        }
        return "redirect:/teacher/dashboard";
    }

    @PostMapping("/update/{id}")
    public String updateQuestionSet(@PathVariable Long id, @ModelAttribute QuestionSet updatedSet) {
        Optional<QuestionSet> existingSetOpt = questionSetRepository.findById(id);
        if (existingSetOpt.isPresent()) {
            QuestionSet existingSet = existingSetOpt.get();
            existingSet.setTitle(updatedSet.getTitle());
            existingSet.setQuestions(updatedSet.getQuestions());
            existingSet.setTotalMarks(updatedSet.getQuestions().stream().mapToInt(q -> q.getMark()).sum());
            questionSetRepository.save(existingSet);
        }
        return "redirect:/teacher/dashboard";
    }

    @PostMapping("/resubmit/{id}")
    public String resubmitQuestionSet(@PathVariable Long id, @RequestParam String feedback) {
        Optional<QuestionSet> questionSetOpt = questionSetRepository.findById(id);
        if (questionSetOpt.isPresent()) {
            QuestionSet questionSet = questionSetOpt.get();
            questionSet.setStatus("PENDING");
            questionSet.setHodFeedback(null);
            questionSetRepository.save(questionSet);
        }
        return "redirect:/teacher/dashboard";
    }
}