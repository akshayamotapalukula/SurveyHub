
package com.survey.controller;

import com.survey.entity.Answer;
import com.survey.entity.Option;
import com.survey.entity.Question;
import com.survey.entity.Response;
import com.survey.entity.Survey;
import com.survey.entity.User;

import com.survey.repository.AnswerRepository;
import com.survey.repository.OptionRepository;
import com.survey.repository.QuestionRepository;
import com.survey.repository.ResponseRepository;
import com.survey.repository.SurveyRepository;
import com.survey.repository.UserRepository;

import com.survey.service.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class PageController {

    private final SurveyRepository surveyRepository;
    private final ResponseRepository responseRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final AnswerRepository answerRepository;
    private final UserService userService;

    public PageController(
            SurveyRepository surveyRepository,
            ResponseRepository responseRepository,
            UserRepository userRepository,
            QuestionRepository questionRepository,
            OptionRepository optionRepository,
            AnswerRepository answerRepository,
            UserService userService) {

        this.surveyRepository = surveyRepository;
        this.responseRepository = responseRepository;
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.answerRepository = answerRepository;
        this.userService = userService;
    }

    // HOME PAGE

    @GetMapping("/")
    public String home() {
        return "index";
    }

    // LOGIN PAGE

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // REGISTRATION PAGE

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // REGISTER USER

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String password,
            Model model) {

        try {
            User user = new User();

            user.setUsername(username);
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setPassword(password);

            userService.registerUser(user);

            return "redirect:/login?registered";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    // USER DASHBOARD

    @GetMapping("/dashboard")
    public String dashboard(
            Model model,
            Authentication authentication) {

        User loggedInUser = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        List<Survey> surveys = surveyRepository.findByUser(loggedInUser);

        long activeSurveys = surveys.stream()
                .filter(s -> "ACTIVE".equals(s.getStatus()))
                .count();

        long draftSurveys = surveys.stream()
                .filter(s -> "DRAFT".equals(s.getStatus()))
                .count();

        long totalResponses = surveys.stream()
                .mapToLong(responseRepository::countBySurvey)
                .sum();

        model.addAttribute("surveys", surveys);
        model.addAttribute("totalSurveys", surveys.size());
        model.addAttribute("activeSurveys", activeSurveys);
        model.addAttribute("draftSurveys", draftSurveys);
        model.addAttribute("totalResponses", totalResponses);

        return "dashboard";
    }

    // CREATE SURVEY PAGE

    @GetMapping("/create-survey")
    public String createSurveyPage() {
        return "create-survey";
    }

    // CREATE SURVEY

    @PostMapping("/create-survey")
    public String createSurvey(
            @RequestParam String title,
            @RequestParam String description,
            Authentication authentication,
            Model model) {

        if (title.isBlank()) {
            model.addAttribute("error", "Survey title is required");
            return "create-survey";
        }

        User loggedInUser = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Survey survey = new Survey();

        survey.setTitle(title);
        survey.setDescription(description);
        survey.setStatus("DRAFT");
        survey.setUser(loggedInUser);

        surveyRepository.save(survey);

        return "redirect:/dashboard";
    }

    // MANAGE QUESTIONS PAGE

    @GetMapping("/manage-questions")
    public String manageQuestions(
            @RequestParam(required = false) Long surveyId,
            Authentication authentication,
            Model model) {

        User loggedInUser = getLoggedInUser(authentication);

        model.addAttribute("surveys", surveyRepository.findByUser(loggedInUser));

        if (surveyId != null) {

            Survey survey = getUserSurvey(surveyId, authentication);

            model.addAttribute("selectedSurvey", survey);

            model.addAttribute(
                    "questions",
                    questionRepository.findBySurveyOrderByDisplayOrderAsc(survey)
            );
        }

        return "manage-questions";
    }

    // ADD QUESTION

    @PostMapping("/manage-questions")
    public String addQuestion(
            @RequestParam Long surveyId,
            @RequestParam String questionText,
            @RequestParam String questionType,
            @RequestParam(defaultValue = "false") boolean required,
            @RequestParam int displayOrder,
            Authentication authentication) {

        Survey survey = getUserSurvey(surveyId, authentication);

        if (questionText.isBlank()) {
            return "redirect:/manage-questions?surveyId=" + surveyId;
        }

        Question question = new Question();

        question.setQuestionText(questionText);
        question.setQuestionType(questionType);
        question.setRequired(required);
        question.setDisplayOrder(displayOrder);
        question.setCreatedAt(LocalDateTime.now());
        question.setSurvey(survey);

        questionRepository.save(question);

        return "redirect:/manage-questions?surveyId=" + surveyId;
    }

    // MANAGE OPTIONS PAGE

    @GetMapping("/manage-options")
    public String manageOptions(
            @RequestParam(required = false) Long questionId,
            Authentication authentication,
            Model model) {

        User loggedInUser = getLoggedInUser(authentication);

        List<Survey> surveys = surveyRepository.findByUser(loggedInUser);

        List<Question> questions = new ArrayList<>();

        for (Survey survey : surveys) {
            questions.addAll(
                    questionRepository.findBySurveyOrderByDisplayOrderAsc(survey)
            );
        }

        model.addAttribute("questions", questions);

        if (questionId != null) {

            Question question = questionRepository.findById(questionId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Question not found"));

            getUserSurvey(question.getSurvey().getId(), authentication);

            model.addAttribute("selectedQuestion", question);

            model.addAttribute(
                    "options",
                    optionRepository.findByQuestionOrderByDisplayOrderAsc(question)
            );
        }

        return "manage-options";
    }

    // ADD OPTION

    @PostMapping("/manage-options")
    public String addOption(
            @RequestParam Long questionId,
            @RequestParam String optionText,
            @RequestParam int displayOrder,
            Authentication authentication) {

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Question not found"));

        getUserSurvey(question.getSurvey().getId(), authentication);

        if (optionText.isBlank()) {
            return "redirect:/manage-options?questionId=" + questionId;
        }

        if (!question.getQuestionType().equals("SINGLE_CHOICE")
                && !question.getQuestionType().equals("MULTIPLE_CHOICE")) {

            return "redirect:/manage-options?questionId=" + questionId;
        }

        Option option = new Option();

        option.setOptionText(optionText);
        option.setDisplayOrder(displayOrder);
        option.setQuestion(question);

        optionRepository.save(option);

        return "redirect:/manage-options?questionId=" + questionId;
    }

    // TAKE SURVEY

    @GetMapping("/take-survey/{token}")
    public String takeSurvey(
            @PathVariable String token,
            Model model) {

        Survey survey = surveyRepository.findByShareToken(token)
                .orElseThrow(() ->
                        new IllegalArgumentException("Survey not found"));

        if (!"ACTIVE".equals(survey.getStatus())) {
            return "survey-unavailable";
        }

        List<Question> questions =
                questionRepository.findBySurveyOrderByDisplayOrderAsc(survey);

        Map<Long, List<Option>> optionsByQuestion = new HashMap<>();

        for (Question question : questions) {
            optionsByQuestion.put(
                    question.getId(),
                    optionRepository.findByQuestionOrderByDisplayOrderAsc(question)
            );
        }

        model.addAttribute("survey", survey);
        model.addAttribute("questions", questions);
        model.addAttribute("optionsByQuestion", optionsByQuestion);

        return "take-survey";
    }

    // SUBMIT SURVEY WITH SESSION DUPLICATE PREVENTION

    @PostMapping("/take-survey/{token}")
    public String submitSurvey(
            @PathVariable String token,
            @RequestParam MultiValueMap<String, String> formData,
            Model model,
            HttpSession session) {

        Survey survey = surveyRepository.findByShareToken(token)
                .orElseThrow(() ->
                        new IllegalArgumentException("Survey not found"));

        if (!"ACTIVE".equals(survey.getStatus())) {
            return "survey-unavailable";
        }

        List<Question> questions =
                questionRepository.findBySurveyOrderByDisplayOrderAsc(survey);

        String sessionKey = "submittedSurvey_" + survey.getId();

        if (Boolean.TRUE.equals(session.getAttribute(sessionKey))) {

            model.addAttribute(
                    "error",
                    "You have already submitted this survey from this browser session."
            );

            Map<Long, List<Option>> optionsByQuestion = new HashMap<>();

            for (Question question : questions) {
                optionsByQuestion.put(
                        question.getId(),
                        optionRepository.findByQuestionOrderByDisplayOrderAsc(question)
                );
            }

            model.addAttribute("survey", survey);
            model.addAttribute("questions", questions);
            model.addAttribute("optionsByQuestion", optionsByQuestion);

            return "take-survey";
        }

        // VALIDATE REQUIRED QUESTIONS

        for (Question question : questions) {

            List<String> values = formData.get("q_" + question.getId());

            if (question.isRequired()
                    && (values == null
                    || values.stream().allMatch(String::isBlank))) {

                model.addAttribute(
                        "error",
                        "Please answer the required question: "
                                + question.getQuestionText()
                );

                Map<Long, List<Option>> optionsByQuestion = new HashMap<>();

                for (Question q : questions) {
                    optionsByQuestion.put(
                            q.getId(),
                            optionRepository.findByQuestionOrderByDisplayOrderAsc(q)
                    );
                }

                model.addAttribute("survey", survey);
                model.addAttribute("questions", questions);
                model.addAttribute("optionsByQuestion", optionsByQuestion);

                return "take-survey";
            }
        }

        // CREATE RESPONSE

        Response response = new Response();

        response.setSurvey(survey);
        response.setSubmittedAt(LocalDateTime.now());
        response.setAnonymous(true);

        responseRepository.save(response);

        // SAVE ANSWERS

        for (Question question : questions) {

            List<String> values = formData.get("q_" + question.getId());

            if (values == null || values.isEmpty()) {
                continue;
            }

            for (String value : values) {

                if (value == null || value.isBlank()) {
                    continue;
                }

                Answer answer = new Answer();

                answer.setResponse(response);
                answer.setQuestion(question);

                if (question.getQuestionType().equals("SINGLE_CHOICE")
                        || question.getQuestionType().equals("MULTIPLE_CHOICE")) {

                    Long optionId = Long.parseLong(value);

                    Option option = optionRepository.findById(optionId)
                            .orElseThrow(() ->
                                    new IllegalArgumentException("Option not found"));

                    if (!option.getQuestion().getId().equals(question.getId())) {
                        throw new IllegalArgumentException(
                                "Selected option does not belong to this question"
                        );
                    }

                    answer.setSelectedOption(option);
                    answer.setAnswerText(option.getOptionText());

                } else {
                    answer.setAnswerText(value);
                }

                answerRepository.save(answer);
            }
        }

        session.setAttribute(sessionKey, true);

        return "redirect:/survey-submitted";
    }

    // SURVEY SUBMITTED

    @GetMapping("/survey-submitted")
    public String surveySubmitted() {
        return "survey-submitted";
    }

    // SURVEY ANALYTICS

    @GetMapping("/survey-results/{surveyId}")
    public String surveyResults(
            @PathVariable Long surveyId,
            Authentication authentication,
            Model model) {

        Survey survey = getUserSurvey(surveyId, authentication);

        List<Question> questions =
                questionRepository.findBySurveyOrderByDisplayOrderAsc(survey);

        List<Map<String, Object>> results = new ArrayList<>();

        for (Question question : questions) {

            List<Answer> answers = answerRepository.findByQuestion(question);

            Map<String, Object> questionResult = new LinkedHashMap<>();

            questionResult.put("questionId", question.getId());
            questionResult.put("questionText", question.getQuestionText());
            questionResult.put("questionType", question.getQuestionType());
            questionResult.put("totalAnswers", answers.size());

            List<String> labels = new ArrayList<>();
            List<Long> counts = new ArrayList<>();
            List<String> textAnswers = new ArrayList<>();

            if (question.getQuestionType().equals("SINGLE_CHOICE")
                    || question.getQuestionType().equals("MULTIPLE_CHOICE")) {

                List<Option> options =
                        optionRepository.findByQuestionOrderByDisplayOrderAsc(question);

                for (Option option : options) {

                    long count = answers.stream()
                            .filter(answer ->
                                    answer.getSelectedOption() != null
                                            && answer.getSelectedOption().getId()
                                            .equals(option.getId()))
                            .count();

                    labels.add(option.getOptionText());
                    counts.add(count);
                }

            } else if (question.getQuestionType().equals("RATING")) {

                for (int rating = 1; rating <= 5; rating++) {

                    String ratingText = String.valueOf(rating);

                    long count = answers.stream()
                            .filter(answer ->
                                    ratingText.equals(answer.getAnswerText()))
                            .count();

                    labels.add(ratingText + " Star");
                    counts.add(count);
                }

            } else if (question.getQuestionType().equals("TEXT")) {

                for (Answer answer : answers) {

                    if (answer.getAnswerText() != null
                            && !answer.getAnswerText().isBlank()) {

                        textAnswers.add(answer.getAnswerText());
                    }
                }
            }

            questionResult.put("labels", labels);
            questionResult.put("counts", counts);
            questionResult.put("textAnswers", textAnswers);

            results.add(questionResult);
        }

        model.addAttribute("survey", survey);
        model.addAttribute("results", results);
        model.addAttribute(
                "totalResponses",
                responseRepository.countBySurvey(survey)
        );

        return "survey-results";
    }

    // EDIT SURVEY PAGE

    @GetMapping("/edit-survey/{surveyId}")
    public String editSurveyPage(
            @PathVariable Long surveyId,
            Authentication authentication,
            Model model) {

        Survey survey = getUserSurvey(surveyId, authentication);

        model.addAttribute("survey", survey);

        return "edit-survey";
    }

    // UPDATE SURVEY

    @PostMapping("/edit-survey/{surveyId}")
    public String updateSurvey(
            @PathVariable Long surveyId,
            @RequestParam String title,
            @RequestParam String description,
            Authentication authentication) {

        Survey survey = getUserSurvey(surveyId, authentication);

        if (title.isBlank()) {
            return "redirect:/edit-survey/" + surveyId;
        }

        survey.setTitle(title);
        survey.setDescription(description);

        surveyRepository.save(survey);

        return "redirect:/dashboard";
    }

    // DELETE SURVEY

    @PostMapping("/delete-survey/{surveyId}")
    public String deleteSurvey(
            @PathVariable Long surveyId,
            Authentication authentication) {

        Survey survey = getUserSurvey(surveyId, authentication);

        surveyRepository.delete(survey);

        return "redirect:/dashboard";
    }

    // EDIT QUESTION PAGE

    @GetMapping("/edit-question/{questionId}")
    public String editQuestionPage(
            @PathVariable Long questionId,
            Authentication authentication,
            Model model) {

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Question not found"));

        getUserSurvey(question.getSurvey().getId(), authentication);

        model.addAttribute("question", question);

        return "edit-question";
    }

    // UPDATE QUESTION

    @PostMapping("/edit-question/{questionId}")
    public String updateQuestion(
            @PathVariable Long questionId,
            @RequestParam String questionText,
            @RequestParam String questionType,
            @RequestParam(defaultValue = "false") boolean required,
            @RequestParam int displayOrder,
            Authentication authentication) {

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Question not found"));

        getUserSurvey(question.getSurvey().getId(), authentication);

        if (questionText.isBlank()) {
            return "redirect:/edit-question/" + questionId;
        }

        question.setQuestionText(questionText);
        question.setQuestionType(questionType);
        question.setRequired(required);
        question.setDisplayOrder(displayOrder);

        questionRepository.save(question);

        return "redirect:/manage-questions?surveyId="
                + question.getSurvey().getId();
    }

    // DELETE QUESTION

    @PostMapping("/delete-question/{questionId}")
    public String deleteQuestion(
            @PathVariable Long questionId,
            Authentication authentication) {

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Question not found"));

        Long surveyId = question.getSurvey().getId();

        getUserSurvey(surveyId, authentication);

        questionRepository.delete(question);

        return "redirect:/manage-questions?surveyId=" + surveyId;
    }

    // EDIT OPTION PAGE

    @GetMapping("/edit-option/{optionId}")
    public String editOptionPage(
            @PathVariable Long optionId,
            Authentication authentication,
            Model model) {

        Option option = optionRepository.findById(optionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Option not found"));

        Long surveyId = option.getQuestion().getSurvey().getId();

        getUserSurvey(surveyId, authentication);

        model.addAttribute("option", option);

        return "edit-option";
    }

    // UPDATE OPTION

    @PostMapping("/edit-option/{optionId}")
    public String updateOption(
            @PathVariable Long optionId,
            @RequestParam String optionText,
            @RequestParam int displayOrder,
            Authentication authentication) {

        Option option = optionRepository.findById(optionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Option not found"));

        Long surveyId = option.getQuestion().getSurvey().getId();

        getUserSurvey(surveyId, authentication);

        if (optionText.isBlank()) {
            return "redirect:/edit-option/" + optionId;
        }

        option.setOptionText(optionText);
        option.setDisplayOrder(displayOrder);

        optionRepository.save(option);

        return "redirect:/manage-options?questionId="
                + option.getQuestion().getId();
    }

    // DELETE OPTION

    @PostMapping("/delete-option/{optionId}")
    public String deleteOption(
            @PathVariable Long optionId,
            Authentication authentication) {

        Option option = optionRepository.findById(optionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Option not found"));

        Long surveyId = option.getQuestion().getSurvey().getId();
        Long questionId = option.getQuestion().getId();

        getUserSurvey(surveyId, authentication);

        if (answerRepository.existsBySelectedOption(option)) {
            return "redirect:/manage-options?questionId="
                    + questionId + "&error=option-used";
        }

        optionRepository.delete(option);

        return "redirect:/manage-options?questionId=" + questionId;
    }

    // ADMIN DASHBOARD

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {

        model.addAttribute("totalUsers", userRepository.countByRole("USER"));
        model.addAttribute("totalSurveys", surveyRepository.count());
        model.addAttribute("totalResponses", responseRepository.count());

        return "admin-dashboard";
    }

    // ADMIN MANAGE USERS

    @GetMapping("/admin/users")
    public String manageUsers(Model model) {

        model.addAttribute("users", userRepository.findByRole("USER"));

        return "admin-users";
    }

    // ADMIN VIEW USER SURVEYS

    @GetMapping("/admin/users/{userId}/surveys")
    public String viewUserSurveys(
            @PathVariable Long userId,
            Model model) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        List<Survey> surveys = surveyRepository.findByUser(user);

        Map<Long, Long> surveyResponseCounts = new HashMap<>();

        for (Survey survey : surveys) {
            surveyResponseCounts.put(
                    survey.getId(),
                    responseRepository.countBySurvey(survey)
            );
        }

        model.addAttribute("user", user);
        model.addAttribute("surveys", surveys);
        model.addAttribute("surveyResponseCounts", surveyResponseCounts);

        return "admin-user-surveys";
    }

    // ADMIN VIEW SURVEY QUESTIONS

    @GetMapping("/admin/surveys/{surveyId}/questions")
    public String viewSurveyQuestions(
            @PathVariable Long surveyId,
            Model model) {

        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() ->
                        new RuntimeException("Survey not found"));

        List<Question> questions =
                questionRepository.findBySurveyOrderByDisplayOrderAsc(survey);

        model.addAttribute("survey", survey);
        model.addAttribute("questions", questions);

        return "admin-survey-questions";
    }

    // GET LOGGED-IN USER

    private User getLoggedInUser(Authentication authentication) {

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));
    }

    // CHECK SURVEY OWNERSHIP

    private Survey getUserSurvey(Long surveyId, Authentication authentication) {

    User loggedInUser = getLoggedInUser(authentication);

    Survey survey = surveyRepository.findById(surveyId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Survey not found"));

    boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));

    if (!isAdmin &&
            (survey.getUser() == null ||
             !survey.getUser().getId().equals(loggedInUser.getId()))) {

        throw new AccessDeniedException(
                "You are not allowed to access this survey");
    }

    return survey;
}
}
