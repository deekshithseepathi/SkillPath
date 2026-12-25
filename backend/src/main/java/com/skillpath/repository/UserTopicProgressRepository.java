package com.skillpath.repository;

import com.skillpath.entity.UserTopicProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserTopicProgressRepository extends JpaRepository<UserTopicProgress, Long> {
    List<UserTopicProgress> findByUserId(Long userId);
    Optional<UserTopicProgress> findByUserIdAndTopicId(Long userId, Long topicId);
}
