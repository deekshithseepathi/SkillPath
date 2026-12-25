package com.skillpath.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public class AssessmentDtos {

    public record AssessmentCatalogItemDto(
            String technology,
            List<String> topics
    ) {}

    public record OptionDto(
            Long id,
            String optionLabel,
            String optionText
    ) {}

    public record QuestionDto(
            Long id,
            String technology,
            String topic,
            String difficultyLevel,
            String questionText,
            List<OptionDto> options
    ) {}

    public record AnswerSubmissionDto(
            @NotNull(message = "Question ID is required")
            Long questionId,
            Long selectedOptionId
    ) {}

    public record SubmitAssessmentRequest(
            @NotBlank(message = "Technology is required")
            String technology,
            @NotBlank(message = "Topic is required")
            String topic,
            @NotEmpty(message = "Answers cannot be empty")
            List<AnswerSubmissionDto> answers
    ) {}

    public record QuestionResultDto(
            Long questionId,
            String questionText,
            Long selectedOptionId,
            String selectedOptionText,
            Long correctOptionId,
            String correctOptionText,
            boolean correct,
            String explanation
    ) {}

    public record AssessmentResultDto(
            Long attemptId,
            String technology,
            String topic,
            int totalQuestions,
            int correctAnswers,
            double scorePercentage,
            String performanceLevel,
            String recommendation,
            Instant createdAt,
            List<QuestionResultDto> details
    ) {}

    public record AssessmentHistoryItemDto(
            Long id,
            String technology,
            String topic,
            int totalQuestions,
            int correctAnswers,
            double scorePercentage,
            String performanceLevel,
            Instant createdAt
    ) {}

    public record WeakTopicDto(
            String technology,
            String topic,
            double averageScore,
            long attemptsCount,
            String recommendation
    ) {}
}
