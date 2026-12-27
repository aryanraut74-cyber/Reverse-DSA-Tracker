package com.dsatracker.repository;

import com.dsatracker.model.QuestionAttempt;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionAttemptRepository extends JpaRepository<QuestionAttempt, Integer> {
    List<QuestionAttempt> findByQuestionIdOrderByCompletedAtDesc(Integer questionId);
}
