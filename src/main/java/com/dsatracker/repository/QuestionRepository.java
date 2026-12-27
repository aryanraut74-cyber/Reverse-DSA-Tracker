package com.dsatracker.repository;

import com.dsatracker.model.Question;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, Integer> {
    Optional<Question> findByLeetcodeNo(Integer leetcodeNo);
    List<Question> findAllByOrderByStepNoAscLeetcodeNoAsc();
    List<Question> findByStepNoOrderByLeetcodeNoAsc(Integer stepNo);
    List<Question> findByStepNoInOrderByStepNoAscLeetcodeNoAsc(Collection<Integer> stepNos);
    List<Question> findByLeetcodeNoInOrderByLeetcodeNoAsc(Collection<Integer> leetcodeNos);
    List<Question> findBySolvedAtNotNullOrderBySolvedAtAsc();
}
