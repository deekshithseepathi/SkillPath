package com.skillpath.repository;

import com.skillpath.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByTechnologyIgnoreCaseAndTopicIgnoreCase(String technology, String topic);

    @Query("SELECT DISTINCT q.technology, q.topic FROM Question q ORDER BY q.technology, q.topic")
    List<Object[]> findDistinctTechnologyTopics();
}
