package com.examprep.controller;

import com.examprep.dto.Dtos.*;
import com.examprep.security.UserPrincipal;
import com.examprep.service.QuizService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {
    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping("/{contentId}/free-sheet")
    public FreePdfViewDto freeSheet(@PathVariable Long contentId, @AuthenticationPrincipal UserPrincipal user) {
        return quizService.getFreePdfView(contentId, user);
    }

    @GetMapping("/{contentId}/start")
    public QuizStartDto start(@PathVariable Long contentId, @AuthenticationPrincipal UserPrincipal user) {
        return quizService.startQuiz(contentId, user);
    }

    @PostMapping("/{contentId}/submit")
    public QuizResultDto submit(@PathVariable Long contentId, @RequestBody SubmitQuizRequest req,
                                @AuthenticationPrincipal UserPrincipal user) {
        return quizService.submitQuiz(contentId, req, user);
    }

    @GetMapping("/{contentId}/solution")
    public SolutionDto solution(@PathVariable Long contentId, @AuthenticationPrincipal UserPrincipal user) {
        return quizService.getSolution(contentId, user);
    }

    @PostMapping("/questions/{questionId}/reason")
    public ReasonResponse reason(@PathVariable Long questionId, @AuthenticationPrincipal UserPrincipal user) {
        return quizService.explainQuestion(questionId, user);
    }
}
