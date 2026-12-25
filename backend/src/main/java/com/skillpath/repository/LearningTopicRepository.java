package com.skillpath.repository;

import com.skillpath.entity.LearningTopic;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearningTopicRepository extends JpaRepository<LearningTopic, Long> {
}
