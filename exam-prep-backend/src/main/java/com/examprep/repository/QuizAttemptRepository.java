package com.examprep.repository;
import com.examprep.model.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    Optional<QuizAttempt> findTopByUserIdAndContentItemIdOrderByAttemptedAtDesc(Long userId, Long contentItemId);
}
