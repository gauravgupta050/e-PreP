package com.examprep.model;

import jakarta.persistence.*;

@Entity @Table(name = "quiz_attempt_answers")
public class QuizAttemptAnswer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "attempt_id", nullable = false) private QuizAttempt attempt;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "question_id", nullable = false) private QuizQuestion question;
    @Column(name = "selected_option", length = 1) private String selectedOption;
    @Column(name = "is_correct", nullable = false) private boolean correct;

    public QuizAttempt getAttempt() { return attempt; }
    public void setAttempt(QuizAttempt a) { this.attempt = a; }
    public QuizQuestion getQuestion() { return question; }
    public void setQuestion(QuizQuestion q) { this.question = q; }
    public String getSelectedOption() { return selectedOption; }
    public void setSelectedOption(String s) { this.selectedOption = s; }
    public boolean isCorrect() { return correct; }
    public void setCorrect(boolean c) { this.correct = c; }
}
