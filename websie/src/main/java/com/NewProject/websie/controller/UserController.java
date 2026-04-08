package com.NewProject.websie.controller;

import com.NewProject.websie.model.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
public class UserController {

    private final Map<String, String> userStore = new HashMap<>();

    @GetMapping("/new")
    public String showRegisterForm(Model model) {

        return "newAccount";
    }

    @PostMapping("/newAccounts")
    public String handleRegister(@ModelAttribute User user, Model model) {
        String gmail = user.getGmail();
        String password = user.getPassword();

        boolean isNew = !userStore.containsKey(gmail);
        userStore.put(gmail, password);

        model.addAttribute("user", new User()); // reset form
        if (isNew) {
            model.addAttribute("popupMessage", "Welcome! Thanks for creating a new account.");
        } else {
            model.addAttribute("popupMessage", "Welcome back! Your account is already registered.");
        }

        //model.addAttribute("redirect", true);
        return "redirect:/options"; // return to same page to show modal and then redirect
    }
}
