package com.examprep.repository;
import com.examprep.model.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {
    List<QuizQuestion> findByContentItemIdOrderByQuestionOrderAscIdAsc(Long contentItemId);
    int countByContentItemId(Long contentItemId);
}
