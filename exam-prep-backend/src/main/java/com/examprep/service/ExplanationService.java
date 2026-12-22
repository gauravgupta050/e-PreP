package com.examprep.service;

import com.examprep.config.AppProperties;
import com.examprep.model.QuizQuestion;
import com.examprep.repository.QuizQuestionRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Generates step-by-step explanations strictly on the backend.
 * The client never sees or communicates with the external AI provider directly.
 */
@Service
public class ExplanationService {
    private static final Logger log = LoggerFactory.getLogger(ExplanationService.class);
    private final AppProperties props;
    private final QuizQuestionRepository questionRepository;
    private final ObjectMapper mapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();

    public ExplanationService(AppProperties props, QuizQuestionRepository questionRepository, ObjectMapper mapper) {
        this.props = props;
        this.questionRepository = questionRepository;
        this.mapper = mapper;
    }

    public String getOrGenerateReason(QuizQuestion q) {
        if (q.getAiExplanation() != null && !q.getAiExplanation().isBlank()) {
            return q.getAiExplanation();
        }
        String apiKey = props.getOpenai().getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            return "The correct answer is option " + q.getCorrectOption()
                    + ". Configure OPENAI_API_KEY on the backend server to enable automatic step-by-step reasoning.";
        }
        try {
            String prompt = String.format(
                    "Explain concisely in 3-5 clear steps why the correct answer is Option %s for this exam question.%n" +
                    "Question: %s%nA) %s%nB) %s%nC) %s%nD) %s",
                    q.getCorrectOption(), q.getQuestionText(),
                    q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD());

            Map<String, Object> body = Map.of(
                    "model", props.getOpenai().getModel(),
                    "temperature", 0.2,
                    "max_tokens", 280,
                    "messages", List.of(
                            Map.of("role", "system", "content", "You are an expert competitive exam tutor. Provide concise, accurate step-by-step explanations without mentioning AI or chatbots."),
                            Map.of("role", "user", "content", prompt)
                    )
            );
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(props.getOpenai().getApiUrl()))
                    .timeout(Duration.ofSeconds(25))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode root = mapper.readTree(response.body());
                String text = root.path("choices").get(0).path("message").path("content").asText().trim();
                if (!text.isBlank()) {
                    q.setAiExplanation(text);
                    questionRepository.save(q);
                    return text;
                }
            }
            log.warn("Explanation API returned status {}", response.statusCode());
        } catch (Exception e) {
            log.error("Failed to generate explanation for question {}", q.getId(), e);
        }
        return "Explanation is temporarily unavailable. Correct option: " + q.getCorrectOption() + ".";
    }
}
