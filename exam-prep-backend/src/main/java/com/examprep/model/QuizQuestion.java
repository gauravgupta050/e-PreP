package com.examprep.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name = "quiz_questions")
public class QuizQuestion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "content_item_id", nullable = false) private ContentItem contentItem;
    @Column(name = "question_order", nullable = false) private int questionOrder = 1;
    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT") private String questionText;
    @Column(name = "option_a", nullable = false, length = 500) private String optionA;
    @Column(name = "option_b", nullable = false, length = 500) private String optionB;
    @Column(name = "option_c", nullable = false, length = 500) private String optionC;
    @Column(name = "option_d", nullable = false, length = 500) private String optionD;
    @Column(name = "correct_option", nullable = false, length = 1, columnDefinition = "CHAR(1)") private String correctOption;
    @Column(nullable = false, precision = 6, scale = 2) private BigDecimal marks = BigDecimal.ONE;
    @Column(name = "ai_explanation", columnDefinition = "TEXT") private String aiExplanation;

    public Long getId() { return id; }
    public ContentItem getContentItem() { return contentItem; }
    public void setContentItem(ContentItem c) { this.contentItem = c; }
    public int getQuestionOrder() { return questionOrder; }
    public void setQuestionOrder(int o) { this.questionOrder = o; }
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String q) { this.questionText = q; }
    public String getOptionA() { return optionA; }
    public void setOptionA(String v) { this.optionA = v; }
    public String getOptionB() { return optionB; }
    public void setOptionB(String v) { this.optionB = v; }
    public String getOptionC() { return optionC; }
    public void setOptionC(String v) { this.optionC = v; }
    public String getOptionD() { return optionD; }
    public void setOptionD(String v) { this.optionD = v; }
    public String getCorrectOption() { return correctOption; }
    public void setCorrectOption(String v) { this.correctOption = v; }
    public BigDecimal getMarks() { return marks; }
    public void setMarks(BigDecimal m) { this.marks = m; }
    public String getAiExplanation() { return aiExplanation; }
    public void setAiExplanation(String e) { this.aiExplanation = e; }
}
