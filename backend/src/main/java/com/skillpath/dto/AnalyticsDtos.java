package com.skillpath.dto;

import java.util.List;
import java.util.Map;

public class AnalyticsDtos {

    public record PathProgressChartItem(
            String pathTitle,
            int completedTopics,
            int totalTopics,
            double completionPercentage
    ) {}

    public record AssessmentTrendItem(
            String label,
            double scorePercentage,
            String technology,
            String topic
    ) {}

    public record StatusCountItem(
            String name,
            long value
    ) {}

    public record WeeklyActivityItem(
            String date,
            int minutes,
            long activities
    ) {}

    public record DashboardAnalyticsDto(
            // Learning
            long totalLearningPaths,
            long enrolledLearningPaths,
            long completedTopics,
            long pendingTopics,
            double overallLearningProgressPercentage,
            List<PathProgressChartItem> learningProgressChart,
            // Assessments
            long totalAssessments,
            double averageAssessmentScore,
            double bestAssessmentScore,
            List<AssessmentDtos.WeakTopicDto> weakestTopics,
            List<AssessmentTrendItem> assessmentPerformanceChart,
            // Projects
            long totalProjects,
            long completedProjects,
            long inProgressProjects,
            List<StatusCountItem> projectCompletionChart,
            // Jobs
            long totalJobApplications,
            long interviewsCount,
            long offersCount,
            long rejectionsCount,
            List<StatusCountItem> jobStatusChart,
            // Weekly activity
            List<WeeklyActivityItem> weeklyActivityChart,
            Map<String, Object> summaryFlags
    ) {}
}
