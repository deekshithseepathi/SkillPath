package com.skillpath.repository;

import com.skillpath.entity.UserLearningPath;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserLearningPathRepository extends JpaRepository<UserLearningPath, Long> {
    List<UserLearningPath> findByUserId(Long userId);
    Optional<UserLearningPath> findByUserIdAndLearningPathId(Long userId, Long learningPathId);
}
