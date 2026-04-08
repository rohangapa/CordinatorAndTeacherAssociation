package com.NewProject.websie.controller;

import com.NewProject.websie.model.Question;
import com.NewProject.websie.model.QuestionSet;
import com.NewProject.websie.model.User;
import com.NewProject.websie.model.login;
import com.NewProject.websie.repository.QuestionRepository;
import com.NewProject.websie.repository.QuestionSetRepository;
import com.NewProject.websie.repository.newAcc;
import com.NewProject.websie.repository.repo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class homepagecontroller {

    @Autowired
    private QuestionService questionService;

    @Autowired
    QuestionRepository questionRepository;

    @Autowired
    QuestionSetRepository questionSetRepository;

    @Autowired
    repo repository;

    @Autowired
    newAcc account;

    @GetMapping("/")
    public String Homepage(Model model) {
        return "homepage";
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("login_data", new login());
        return "login";
    }
    @PostMapping("/loginpage")
    public String loginned_data(@ModelAttribute("login_data") login logins,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        String gmail = logins.getGmail();
        String pass = logins.getPassword();

        try {
            // Use findByGmailAndPassword for authentication
            Optional<login> existingUser = repository.findByGmailAndPassword(gmail, pass);

            if (existingUser.isPresent()) {
                // Successful login
                Optional<User> userOpt = account.getUserByEmail(gmail);

                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    session.setAttribute("userGmail", gmail);
                    session.setAttribute("userName", user.getFirstName() + " " + user.getLastName());
                    session.setAttribute("userRole", user.getRole());
                    session.setAttribute("userDepartment", user.getDepartment());

                    // Redirect based on role
                    if ("hod".equalsIgnoreCase(user.getRole())) {
                        return "redirect:/hod/dashboard";
                    } else {
                        return "redirect:/options";
                    }
                } else {
                    // Create basic user if doesn't exist
                    User newUser = new User();
                    newUser.setGmail(gmail);
                    newUser.setPassword(pass);
                    newUser.setFirstName("User");
                    newUser.setLastName("");
                    newUser.setRole("teacher");
                    newUser.setDepartment("IT");
                    account.save(newUser);

                    session.setAttribute("userGmail", gmail);
                    session.setAttribute("userName", "User");
                    session.setAttribute("userRole", "teacher");
                    session.setAttribute("userDepartment", "IT");
                    return "redirect:/options";
                }
            } else {
                // Failed login - return to login page with error
                redirectAttributes.addFlashAttribute("loginError", "Invalid email or password");
                return "redirect:/login?error=true";
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("loginError", "Login failed: " + e.getMessage());
            return "redirect:/login?error=true";
        }
    }
    // Alternative method if you want to use List instead of Optional
    @PostMapping("/loginpage-alt")
    public String loginned_data_alternative(@ModelAttribute("login_data") login logins,
                                            HttpSession session,
                                            RedirectAttributes redirectAttributes) {
        String gmail = logins.getGmail();
        String pass = logins.getPassword();

        try {
            // Use findByGmailAndPassword for authentication
            Optional<login> existingUser = repository.findByGmailAndPassword(gmail, pass);

            if (existingUser.isPresent()) {
                // Using List approach
                List<User> users = account.findByGmail(gmail);

                if (!users.isEmpty()) {
                    User user = users.get(0); // Take the first user
                    session.setAttribute("userGmail", gmail);
                    session.setAttribute("userName", user.getFirstName() + " " + user.getLastName());
                    session.setAttribute("userRole", user.getRole());
                    session.setAttribute("userDepartment", user.getDepartment());

                    if ("hod".equalsIgnoreCase(user.getRole())) {
                        return "redirect:/hod/dashboard";
                    } else {
                        return "redirect:/options";
                    }
                } else {
                    // Create new user
                    User newUser = new User();
                    newUser.setGmail(gmail);
                    newUser.setPassword(pass);
                    newUser.setFirstName("User");
                    newUser.setLastName("");
                    newUser.setRole("teacher");
                    newUser.setDepartment("IT");
                    account.save(newUser);

                    session.setAttribute("userGmail", gmail);
                    session.setAttribute("userName", "User");
                    session.setAttribute("userRole", "teacher");
                    session.setAttribute("userDepartment", "IT");
                    return "redirect:/options";
                }
            } else {
                redirectAttributes.addFlashAttribute("error", "Invalid email or password");
                return "redirect:/login";
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Login failed: " + e.getMessage());
            return "redirect:/login";
        }
    }

    // Rest of your controller methods remain the same...
    @GetMapping("/options")
    public String option_page(Model model, HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        String name = (String) session.getAttribute("userName");

        if (role != null) {
            model.addAttribute("userRole", role);
            model.addAttribute("userName", name);
        } else {
            return "redirect:/login";
        }
        return "options";
    }

    @GetMapping("/newacc")
    public String newacco(Model model) {
        model.addAttribute("user", new User());
        return "newAccount";
    }

    @PostMapping("/accountadded")
    public String account_added(@ModelAttribute("user") User user,
                                RedirectAttributes redirectAttributes) {
        try {
            // Check if user already exists in User table
            if (account.existsByGmail(user.getGmail())) {
                redirectAttributes.addFlashAttribute("error", "Email already registered!");
                return "redirect:/newacc";
            }

            // Check if login already exists
            if (repository.existsByGmail(user.getGmail())) {
                redirectAttributes.addFlashAttribute("error", "Email already registered in login system!");
                return "redirect:/newacc";
            }

            // Save user
            account.save(user);

            // Save login credentials
            login loginUser = new login(user.getGmail(), user.getPassword());
            repository.save(loginUser);

            redirectAttributes.addFlashAttribute("success", "Account created successfully! Please login.");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error creating account: " + e.getMessage());
            return "redirect:/newacc";
        }

        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/features")
    public String FeaturePages(Model model) {
        return "features";
    }

    // Store temporary questions in session instead of class variable
    @GetMapping("/enterQuestions")
    public String showForm(Model model, HttpSession session) {
        String userGmail = (String) session.getAttribute("userGmail");
        if (userGmail == null) {
            return "redirect:/login";
        }

        // Get temporary questions from session
        List<Question> tempQuestions = (List<Question>) session.getAttribute("tempQuestions");
        if (tempQuestions == null) {
            tempQuestions = new ArrayList<>();
            session.setAttribute("tempQuestions", tempQuestions);
        }

        model.addAttribute("questions", tempQuestions);
        return "enter-questions";
    }

    @PostMapping("/addQuestion")
    public String addQuestion(@RequestParam String questionText,
                              @RequestParam int questionMark,
                              @RequestParam String paperTitle,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        String userGmail = (String) session.getAttribute("userGmail");
        String department = (String) session.getAttribute("userDepartment");

        if (userGmail == null) {
            return "redirect:/login";
        }

        // Get temporary questions from session
        List<Question> tempQuestions = (List<Question>) session.getAttribute("tempQuestions");
        if (tempQuestions == null) {
            tempQuestions = new ArrayList<>();
        }

        // Save paper title in session
        session.setAttribute("currentPaperTitle", paperTitle);

        Question newQuestion = new Question(questionText, questionMark, paperTitle, userGmail, department);
        tempQuestions.add(newQuestion);
        session.setAttribute("tempQuestions", tempQuestions);

        redirectAttributes.addFlashAttribute("success", "Question added successfully!");
        return "redirect:/enterQuestions";
    }

    @PostMapping("/uploadQuestions")
    public String uploadQuestions(@RequestParam("file") MultipartFile file,
                                  @RequestParam String paperTitle,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        String userGmail = (String) session.getAttribute("userGmail");
        String department = (String) session.getAttribute("userDepartment");

        if (userGmail == null) {
            return "redirect:/login";
        }

        try {
            List<Question> parsedQuestions = questionService.parseQuestionsFromFile(file, paperTitle, userGmail, department);

            // Get temporary questions from session
            List<Question> tempQuestions = (List<Question>) session.getAttribute("tempQuestions");
            if (tempQuestions == null) {
                tempQuestions = new ArrayList<>();
            }

            tempQuestions.addAll(parsedQuestions);
            session.setAttribute("tempQuestions", tempQuestions);
            session.setAttribute("currentPaperTitle", paperTitle);

            redirectAttributes.addFlashAttribute("success", parsedQuestions.size() + " questions uploaded successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error processing file: " + e.getMessage());
        }

        return "redirect:/enterQuestions";
    }

    @GetMapping("/generateForm")
    public String showGenerateForm(Model model, HttpSession session) {
        String userGmail = (String) session.getAttribute("userGmail");
        if (userGmail == null) {
            return "redirect:/login";
        }

        List<Question> tempQuestions = (List<Question>) session.getAttribute("tempQuestions");
        if (tempQuestions == null || tempQuestions.isEmpty()) {
            model.addAttribute("error", "No questions available. Please add questions first.");
            return "redirect:/enterQuestions";
        }

        model.addAttribute("available", getMarkWiseCount(tempQuestions));
        model.addAttribute("paperTitle", session.getAttribute("currentPaperTitle"));
        return "generate-paper-form";
    }

    private Map<Integer, Long> getMarkWiseCount(List<Question> questions) {
        // Create a copy to avoid modification issues
        List<Question> questionsCopy = new ArrayList<>(questions);
        return questionsCopy.stream()
                .collect(Collectors.groupingBy(Question::getMark, Collectors.counting()));
    }

    @PostMapping("/generatePaper")
    public String generatePaper(@RequestParam int totalMarks,
                                @RequestParam(required = false) List<Integer> questionTypes,
                                @RequestParam String paperTitle,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        String userGmail = (String) session.getAttribute("userGmail");
        String department = (String) session.getAttribute("userDepartment");

        if (userGmail == null) {
            return "redirect:/login";
        }

        // Get temporary questions from session
        List<Question> tempQuestions = (List<Question>) session.getAttribute("tempQuestions");
        if (tempQuestions == null || tempQuestions.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "No questions available. Please add questions first.");
            return "redirect:/enterQuestions";
        }

        // Create a copy to avoid modification issues
        List<Question> questionsCopy = new ArrayList<>(tempQuestions);
        List<Integer> allowedMarks = questionTypes != null ? new ArrayList<>(questionTypes) : null;

        // Generate paper
        List<Question> selected = generatePaperFromPool(questionsCopy, totalMarks, allowedMarks);

        if (selected.isEmpty()) {
            model.addAttribute("error", "Could not generate paper with selected criteria. Try different marks combination.");
            model.addAttribute("available", getMarkWiseCount(questionsCopy));
            model.addAttribute("paperTitle", paperTitle);
            return "generate-paper-form";
        }

        // Save as QuestionSet
        QuestionSet questionSet = new QuestionSet(paperTitle, userGmail, department, selected);
        questionSet = questionSetRepository.save(questionSet);

        // Clear temporary questions after saving
        session.removeAttribute("tempQuestions");
        session.removeAttribute("currentPaperTitle");

        // Add attributes for the result page
        model.addAttribute("generated", selected);
        model.addAttribute("totalMarks", totalMarks);
        model.addAttribute("paperTitle", paperTitle);
        model.addAttribute("questionSetId", questionSet.getId());

        return "paper-result";
    }
    private List<Question> generatePaperFromPool(List<Question> pool, int totalMarks, List<Integer> allowedMarks) {
        List<Question> poolCopy = new ArrayList<>(pool);
        List<Integer> marksCopy;

        if (allowedMarks == null || allowedMarks.isEmpty()) {
            marksCopy = poolCopy.stream()
                    .map(Question::getMark)
                    .distinct()
                    .collect(Collectors.toList());
        } else {
            marksCopy = new ArrayList<>(allowedMarks);
        }

        List<Question> filteredPool = poolCopy.stream()
                .filter(q -> marksCopy.contains(q.getMark()))
                .collect(Collectors.toList());

        Collections.shuffle(filteredPool);

        List<Question> result = new ArrayList<>();
        int sum = 0;

        for (Question q : filteredPool) {
            if (sum + q.getMark() <= totalMarks) {
                result.add(q);
                sum += q.getMark();
                if (sum == totalMarks) break;
            }
        }

        return result;
    }

    @PostMapping("/sendToHod")
    public ResponseEntity<Void> sendToHod(@RequestBody Map<String, Object> payload, HttpSession session) {
        try {
            @SuppressWarnings("unchecked")
            List<String> questions = (List<String>) payload.get("questions");

            // Safely parse the questionSetId
            Long questionSetId = null;
            Object idObj = payload.get("questionSetId");
            if (idObj instanceof Number) {
                questionSetId = ((Number) idObj).longValue();
            } else if (idObj instanceof String) {
                questionSetId = Long.parseLong((String) idObj);
            }

            if (questionSetId != null) {
                Optional<QuestionSet> questionSetOpt = questionSetRepository.findById(questionSetId);
                if (questionSetOpt.isPresent()) {
                    QuestionSet questionSet = questionSetOpt.get();
                    questionSet.setStatus("PENDING");
                    questionSetRepository.save(questionSet);
                }
            }

            session.setAttribute("lastGeneratedQuestions", questions);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping("/hod")
    public String showHodPage(Model model, HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || !"hod".equalsIgnoreCase(role)) {
            return "redirect:/login";
        }
        return "HOD";
    }
}