package com.skillpath.dto;

import com.skillpath.entity.UserTopicProgress.Status;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class LearningDtos {

    public record PrerequisiteDto(
            Long id,
            String title,
            boolean completed
    ) {}

    public record TopicDto(
            Long id,
            int topicOrder,
            String title,
            String description,
            int estimatedHours,
            String resourceSummary,
            Status status,
            boolean unlocked,
            String notes,
            List<PrerequisiteDto> prerequisites
    ) {}

    public record StageDto(
            Long id,
            int stageOrder,
            String title,
            String description,
            int estimatedHours,
            int completedTopics,
            int totalTopics,
            List<TopicDto> topics
    ) {}

    public record LearningPathSummaryDto(
            Long id,
            String slug,
            String title,
            String description,
            String difficultyLevel,
            int estimatedWeeks,
            int totalStages,
            int totalTopics,
            int completedTopics,
            double completionPercentage,
            boolean enrolled,
            boolean active
    ) {}

    public record LearningPathDetailDto(
            Long id,
            String slug,
            String title,
            String description,
            String difficultyLevel,
            int estimatedWeeks,
            boolean enrolled,
            boolean active,
            int completedTopics,
            int totalTopics,
            double completionPercentage,
            List<StageDto> stages
    ) {}

    public record UpdateTopicProgressRequest(
            @NotNull(message = "Status is required")
            Status status,
            String notes,
            Integer durationMinutes
    ) {}
}
