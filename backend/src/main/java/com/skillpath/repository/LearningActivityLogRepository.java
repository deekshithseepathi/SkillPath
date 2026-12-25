package com.skillpath.repository;

import com.skillpath.entity.LearningActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LearningActivityLogRepository extends JpaRepository<LearningActivityLog, Long> {
    List<LearningActivityLog> findByUserIdAndActivityDateGreaterThanEqualOrderByActivityDateAsc(Long userId, LocalDate fromDate);
}
