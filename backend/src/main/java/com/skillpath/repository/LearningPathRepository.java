package com.skillpath.repository;

import com.skillpath.entity.LearningPath;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LearningPathRepository extends JpaRepository<LearningPath, Long> {
    Optional<LearningPath> findBySlug(String slug);
}
