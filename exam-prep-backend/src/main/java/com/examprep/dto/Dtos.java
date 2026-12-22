package com.examprep.dto;

import com.examprep.model.AccessLevel;
import com.examprep.model.ContentType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class Dtos {
    public record RegisterRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @NotBlank @Email @Size(max = 190) String email,
            @NotBlank @Size(min = 6, max = 72) String password) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record UserInfo(Long id, String fullName, String email, String role, List<String> subscribedCourseCodes) {}
    public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds, UserInfo user) {}

    public record ExamCardDto(Long rootFolderId, Long courseId, String courseCode, String name, String description, int pricePaise, String currency) {}
    public record BreadcrumbDto(Long id, String name) {}
    public record FolderSummaryDto(Long id, String name, String description, Long courseId, String courseCode, Long parentId) {}

    public record AttemptSummaryDto(Long attemptId, int totalQuestions, int correctCount, BigDecimal totalMarks, BigDecimal maxMarks, Instant attemptedAt) {}

    public record ContentItemDto(
            Long id, Long folderId, Long courseId, String courseCode, String courseName,
            String title, String description, ContentType contentType, AccessLevel accessLevel,
            boolean accessible, boolean hasFile, String videoUrl, Integer durationMinutes,
            int questionCount, AttemptSummaryDto latestAttempt, Instant createdAt) {}

    public record FolderViewDto(
            FolderSummaryDto folder,
            List<BreadcrumbDto> breadcrumbs,
            boolean subscribedToCourse,
            List<FolderSummaryDto> subFolders,
            List<ContentItemDto> contents) {}

    public record CreateFolderRequest(
            @NotBlank @Size(max = 150) String name,
            String description,
            @NotNull Long courseId,
            Long parentId) {}

    public record CourseDto(Long id, String code, String name, String description, int pricePaise, String currency, int durationDays, boolean subscribed) {}
    public record PurchaseResponse(String orderReference, String courseCode, String status, int amountPaise, String currency) {}

    public record QuestionPublicDto(Long id, int questionOrder, String questionText, String optionA, String optionB, String optionC, String optionD, BigDecimal marks) {}
    public record QuestionWithAnswerDto(Long id, int questionOrder, String questionText, String optionA, String optionB, String optionC, String optionD, String correctOption, BigDecimal marks, String selectedOption, Boolean isCorrect, String explanation) {}

    public record QuizStartDto(Long contentItemId, String title, String courseCode, Integer durationMinutes, List<QuestionPublicDto> questions) {}
    public record SubmitQuizRequest(Map<Long, String> answers) {}
    public record QuizResultDto(Long attemptId, Long contentItemId, String title, int totalQuestions, int correctCount, int wrongCount, int unansweredCount, BigDecimal totalMarks, BigDecimal maxMarks) {}
    public record SolutionDto(Long contentItemId, String title, String courseCode, AttemptSummaryDto attempt, List<QuestionWithAnswerDto> questions) {}
    public record ReasonResponse(Long questionId, String reason) {}

    public record CreateQuestionRequest(
            @NotBlank String questionText,
            @NotBlank String optionA,
            @NotBlank String optionB,
            @NotBlank String optionC,
            @NotBlank String optionD,
            @NotBlank @Pattern(regexp = "[ABCD]") String correctOption,
            BigDecimal marks) {}

    public record FreePdfViewDto(Long contentItemId, String title, String description, boolean hasFile, List<QuestionWithAnswerDto> questions) {}
}
