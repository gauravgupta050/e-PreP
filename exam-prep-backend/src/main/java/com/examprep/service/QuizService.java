package com.examprep.service;

import com.examprep.dto.Dtos.*;
import com.examprep.exception.ApiException;
import com.examprep.model.*;
import com.examprep.repository.*;
import com.examprep.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class QuizService {
    private final ContentItemRepository contentRepo;
    private final QuizQuestionRepository questionRepo;
    private final QuizAttemptRepository attemptRepo;
    private final QuizAttemptAnswerRepository answerRepo;
    private final UserRepository userRepo;
    private final SubscriptionService subService;
    private final ExplanationService explanationService;

    public QuizService(ContentItemRepository contentRepo, QuizQuestionRepository questionRepo,
                       QuizAttemptRepository attemptRepo, QuizAttemptAnswerRepository answerRepo,
                       UserRepository userRepo, SubscriptionService subService,
                       ExplanationService explanationService) {
        this.contentRepo = contentRepo;
        this.questionRepo = questionRepo;
        this.attemptRepo = attemptRepo;
        this.answerRepo = answerRepo;
        this.userRepo = userRepo;
        this.subService = subService;
        this.explanationService = explanationService;
    }

    public FreePdfViewDto getFreePdfView(Long contentId, UserPrincipal user) {
        ContentItem item = requireItem(contentId);
        if (item.getAccessLevel() == AccessLevel.SUBSCRIPTION &&
                !subService.isSubscribedToCourse(user.getId(), item.getCourse().getId(), user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Subscription required for " + item.getCourse().getName());
        }
        List<QuestionWithAnswerDto> qs = questionRepo.findByContentItemIdOrderByQuestionOrderAscIdAsc(contentId)
                .stream().map(q -> new QuestionWithAnswerDto(
                        q.getId(), q.getQuestionOrder(), q.getQuestionText(),
                        q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD(),
                        q.getCorrectOption(), q.getMarks(), null, null, q.getAiExplanation()))
                .toList();
        return new FreePdfViewDto(item.getId(), item.getTitle(), item.getDescription(), item.getStoredFilename() != null, qs);
    }

    public QuizStartDto startQuiz(Long contentId, UserPrincipal user) {
        ContentItem item = requireItem(contentId);
        requireAccess(item, user);
        List<QuestionPublicDto> qs = questionRepo.findByContentItemIdOrderByQuestionOrderAscIdAsc(contentId)
                .stream().map(q -> new QuestionPublicDto(
                        q.getId(), q.getQuestionOrder(), q.getQuestionText(),
                        q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD(), q.getMarks()))
                .toList();
        return new QuizStartDto(item.getId(), item.getTitle(), item.getCourse().getCode(), item.getDurationMinutes(), qs);
    }

    @Transactional
    public QuizResultDto submitQuiz(Long contentId, SubmitQuizRequest req, UserPrincipal user) {
        ContentItem item = requireItem(contentId);
        requireAccess(item, user);
        List<QuizQuestion> questions = questionRepo.findByContentItemIdOrderByQuestionOrderAscIdAsc(contentId);
        if (questions.isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST, "No questions configured for this quiz.");

        Map<Long, String> submitted = req.answers() == null ? Map.of() : req.answers();
        int correct = 0, wrong = 0, unanswered = 0;
        BigDecimal totalMarks = BigDecimal.ZERO, maxMarks = BigDecimal.ZERO;

        User u = userRepo.getReferenceById(user.getId());
        QuizAttempt attempt = new QuizAttempt();
        attempt.setUser(u);
        attempt.setContentItem(item);
        attempt.setTotalQuestions(questions.size());

        List<QuizAttemptAnswer> savedAnswers = new ArrayList<>();
        for (QuizQuestion q : questions) {
            maxMarks = maxMarks.add(q.getMarks());
            String picked = submitted.get(q.getId());
            String normalized = (picked == null || picked.isBlank()) ? null : picked.trim().toUpperCase();
            boolean isCorrect = false;
            if (normalized == null) {
                unanswered++;
            } else if (normalized.equalsIgnoreCase(q.getCorrectOption())) {
                correct++;
                isCorrect = true;
                totalMarks = totalMarks.add(q.getMarks());
            } else {
                wrong++;
            }
            QuizAttemptAnswer ans = new QuizAttemptAnswer();
            ans.setAttempt(attempt);
            ans.setQuestion(q);
            ans.setSelectedOption(normalized);
            ans.setCorrect(isCorrect);
            savedAnswers.add(ans);
        }

        attempt.setCorrectCount(correct);
        attempt.setWrongCount(wrong);
        attempt.setUnansweredCount(unanswered);
        attempt.setTotalMarks(totalMarks);
        attempt.setMaxMarks(maxMarks);
        attempt = attemptRepo.save(attempt);
        answerRepo.saveAll(savedAnswers);

        return new QuizResultDto(attempt.getId(), item.getId(), item.getTitle(),
                questions.size(), correct, wrong, unanswered, totalMarks, maxMarks);
    }

    public SolutionDto getSolution(Long contentId, UserPrincipal user) {
        ContentItem item = requireItem(contentId);
        requireAccess(item, user);
        QuizAttempt latest = attemptRepo.findTopByUserIdAndContentItemIdOrderByAttemptedAtDesc(user.getId(), contentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Attempt this quiz first to view solutions."));

        Map<Long, QuizAttemptAnswer> ansMap = answerRepo.findByAttemptId(latest.getId())
                .stream().collect(Collectors.toMap(a -> a.getQuestion().getId(), a -> a));

        List<QuestionWithAnswerDto> qs = questionRepo.findByContentItemIdOrderByQuestionOrderAscIdAsc(contentId)
                .stream().map(q -> {
                    QuizAttemptAnswer a = ansMap.get(q.getId());
                    return new QuestionWithAnswerDto(
                            q.getId(), q.getQuestionOrder(), q.getQuestionText(),
                            q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD(),
                            q.getCorrectOption(), q.getMarks(),
                            a == null ? null : a.getSelectedOption(),
                            a != null && a.isCorrect(),
                            q.getAiExplanation());
                }).toList();

        AttemptSummaryDto summary = new AttemptSummaryDto(latest.getId(), latest.getTotalQuestions(),
                latest.getCorrectCount(), latest.getTotalMarks(), latest.getMaxMarks(), latest.getAttemptedAt());
        return new SolutionDto(item.getId(), item.getTitle(), item.getCourse().getCode(), summary, qs);
    }

    public ReasonResponse explainQuestion(Long questionId, UserPrincipal user) {
        QuizQuestion q = questionRepo.findById(questionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Question not found."));
        requireAccess(q.getContentItem(), user);
        return new ReasonResponse(q.getId(), explanationService.getOrGenerateReason(q));
    }

    @Transactional
    public QuizQuestion addQuestion(Long contentId, CreateQuestionRequest req) {
        ContentItem item = requireItem(contentId);
        int nextOrder = questionRepo.countByContentItemId(contentId) + 1;
        QuizQuestion q = new QuizQuestion();
        q.setContentItem(item);
        q.setQuestionOrder(nextOrder);
        q.setQuestionText(req.questionText().trim());
        q.setOptionA(req.optionA().trim());
        q.setOptionB(req.optionB().trim());
        q.setOptionC(req.optionC().trim());
        q.setOptionD(req.optionD().trim());
        q.setCorrectOption(req.correctOption().toUpperCase());
        q.setMarks(req.marks() == null ? BigDecimal.ONE : req.marks());
        return questionRepo.save(q);
    }

    private ContentItem requireItem(Long id) {
        return contentRepo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Content not found."));
    }

    private void requireAccess(ContentItem item, UserPrincipal user) {
        if (item.getAccessLevel() == AccessLevel.SUBSCRIPTION &&
                !subService.isSubscribedToCourse(user.getId(), item.getCourse().getId(), user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Purchase " + item.getCourse().getName() + " to access this content.");
        }
    }
}
