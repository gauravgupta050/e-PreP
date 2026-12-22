package com.examprep.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity @Table(name = "quiz_attempts")
public class QuizAttempt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private User user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "content_item_id", nullable = false) private ContentItem contentItem;
    @Column(name = "total_questions", nullable = false) private int totalQuestions;
    @Column(name = "correct_count", nullable = false) private int correctCount;
    @Column(name = "wrong_count", nullable = false) private int wrongCount;
    @Column(name = "unanswered_count", nullable = false) private int unansweredCount;
    @Column(name = "total_marks", nullable = false, precision = 8, scale = 2) private BigDecimal totalMarks;
    @Column(name = "max_marks", nullable = false, precision = 8, scale = 2) private BigDecimal maxMarks;
    @Column(name = "attempted_at", nullable = false, updatable = false) private Instant attemptedAt = Instant.now();

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User u) { this.user = u; }
    public ContentItem getContentItem() { return contentItem; }
    public void setContentItem(ContentItem c) { this.contentItem = c; }
    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int v) { this.totalQuestions = v; }
    public int getCorrectCount() { return correctCount; }
    public void setCorrectCount(int v) { this.correctCount = v; }
    public int getWrongCount() { return wrongCount; }
    public void setWrongCount(int v) { this.wrongCount = v; }
    public int getUnansweredCount() { return unansweredCount; }
    public void setUnansweredCount(int v) { this.unansweredCount = v; }
    public BigDecimal getTotalMarks() { return totalMarks; }
    public void setTotalMarks(BigDecimal v) { this.totalMarks = v; }
    public BigDecimal getMaxMarks() { return maxMarks; }
    public void setMaxMarks(BigDecimal v) { this.maxMarks = v; }
    public Instant getAttemptedAt() { return attemptedAt; }
}
