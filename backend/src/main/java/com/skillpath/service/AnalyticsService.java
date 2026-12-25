package com.skillpath.service;

import com.skillpath.dto.AnalyticsDtos.*;
import com.skillpath.dto.AssessmentDtos.WeakTopicDto;
import com.skillpath.dto.LearningDtos.LearningPathSummaryDto;
import com.skillpath.entity.*;
import com.skillpath.entity.JobApplication.ApplicationStatus;
import com.skillpath.entity.Project.ProjectStatus;
import com.skillpath.repository.*;
import com.skillpath.security.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Aggregates real database metrics across Learning, Assessments, Projects, and Jobs
 * for the authenticated user's analytics dashboard.
 */
@Service
public class AnalyticsService {

    private final LearningService learningService;
    private final AssessmentService assessmentService;
    private final AssessmentAttemptRepository attemptRepository;
    private final ProjectRepository projectRepository;
    private final JobApplicationRepository jobRepository;
    private final LearningActivityLogRepository activityLogRepository;
    private final CurrentUserProvider currentUserProvider;

    public AnalyticsService(
            LearningService learningService,
            AssessmentService assessmentService,
            AssessmentAttemptRepository attemptRepository,
            ProjectRepository projectRepository,
            JobApplicationRepository jobRepository,
            LearningActivityLogRepository activityLogRepository,
            CurrentUserProvider currentUserProvider) {
        this.learningService = learningService;
        this.assessmentService = assessmentService;
        this.attemptRepository = attemptRepository;
        this.projectRepository = projectRepository;
        this.jobRepository = jobRepository;
        this.activityLogRepository = activityLogRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public DashboardAnalyticsDto getDashboardAnalytics() {
        User user = currentUserProvider.getCurrentUser();

        // 1. Learning analytics
        List<LearningPathSummaryDto> paths = learningService.getAllLearningPaths();
        long totalPaths = paths.size();
        long enrolledPaths = paths.stream().filter(LearningPathSummaryDto::enrolled).count();
        long totalTopics = paths.stream().filter(LearningPathSummaryDto::enrolled)
                .mapToLong(LearningPathSummaryDto::totalTopics).sum();
        long completedTopics = paths.stream().filter(LearningPathSummaryDto::enrolled)
                .mapToLong(LearningPathSummaryDto::completedTopics).sum();
        long pendingTopics = Math.max(0, totalTopics - completedTopics);
        double overallLearningPct = totalTopics == 0 ? 0.0
                : Math.round((completedTopics * 100.0 / totalTopics) * 100.0) / 100.0;

        List<PathProgressChartItem> learningChart = paths.stream()
                .map(p -> new PathProgressChartItem(
                        p.title(), p.completedTopics(), p.totalTopics(), p.completionPercentage()))
                .toList();

        // 2. Assessment analytics
        List<AssessmentAttempt> attempts = attemptRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        long totalAssessments = attempts.size();
        double avgScore = attempts.isEmpty() ? 0.0
                : Math.round(attempts.stream().mapToDouble(AssessmentAttempt::getScorePercentage).average().orElse(0.0) * 100.0) / 100.0;
        double bestScore = attempts.stream().mapToDouble(AssessmentAttempt::getScorePercentage).max().orElse(0.0);
        List<WeakTopicDto> weakTopics = assessmentService.computeWeakTopics(attempts);

        List<AssessmentAttempt> recentReversed = new ArrayList<>(attempts.stream().limit(10).toList());
        Collections.reverse(recentReversed);
        List<AssessmentTrendItem> assessmentChart = recentReversed.stream()
                .map(a -> new AssessmentTrendItem(
                        a.getTopic(),
                        a.getScorePercentage(),
                        a.getTechnology(),
                        a.getTopic()
                ))
                .toList();

        // 3. Project analytics
        List<Project> projects = projectRepository.findByUserIdOrderByUpdatedAtDesc(user.getId());
        long totalProjects = projects.size();
        long completedProjects = projects.stream().filter(p -> p.getStatus() == ProjectStatus.COMPLETED).count();
        long inProgressProjects = projects.stream().filter(p -> p.getStatus() == ProjectStatus.IN_PROGRESS).count();
        long planningProjects = projects.stream().filter(p -> p.getStatus() == ProjectStatus.PLANNING).count();

        List<StatusCountItem> projectChart = List.of(
                new StatusCountItem("Planning", planningProjects),
                new StatusCountItem("In Progress", inProgressProjects),
                new StatusCountItem("Completed", completedProjects)
        );

        // 4. Job analytics
        List<JobApplication> jobs = jobRepository.findByUserIdOrderByApplicationDateDesc(user.getId());
        long totalJobs = jobs.size();
        long interviews = jobs.stream().filter(j -> j.getStatus() == ApplicationStatus.INTERVIEW_SCHEDULED).count();
        long offers = jobs.stream().filter(j -> j.getStatus() == ApplicationStatus.SELECTED).count();
        long rejections = jobs.stream().filter(j -> j.getStatus() == ApplicationStatus.REJECTED).count();

        Map<ApplicationStatus, Long> statusCounts = jobs.stream()
                .collect(Collectors.groupingBy(JobApplication::getStatus, Collectors.counting()));
        List<StatusCountItem> jobChart = Arrays.stream(ApplicationStatus.values())
                .map(s -> new StatusCountItem(s.name(), statusCounts.getOrDefault(s, 0L)))
                .filter(item -> item.value() > 0)
                .toList();

        // 5. Weekly activity chart (last 7 days)
        LocalDate startDate = LocalDate.now().minusDays(6);
        List<LearningActivityLog> logs = activityLogRepository
                .findByUserIdAndActivityDateGreaterThanEqualOrderByActivityDateAsc(user.getId(), startDate);
        Map<LocalDate, List<LearningActivityLog>> logsByDate = logs.stream()
                .collect(Collectors.groupingBy(LearningActivityLog::getActivityDate));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd");
        List<WeeklyActivityItem> weeklyChart = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate d = startDate.plusDays(i);
            List<LearningActivityLog> dayLogs = logsByDate.getOrDefault(d, List.of());
            int minutes = dayLogs.stream().mapToInt(LearningActivityLog::getDurationMinutes).sum();
            weeklyChart.add(new WeeklyActivityItem(d.format(fmt), minutes, dayLogs.size()));
        }

        return new DashboardAnalyticsDto(
                totalPaths,
                enrolledPaths,
                completedTopics,
                pendingTopics,
                overallLearningPct,
                learningChart,
                totalAssessments,
                avgScore,
                bestScore,
                weakTopics,
                assessmentChart,
                totalProjects,
                completedProjects,
                inProgressProjects,
                projectChart,
                totalJobs,
                interviews,
                offers,
                rejections,
                jobChart,
                weeklyChart,
                Map.of("hasActivity", !logs.isEmpty())
        );
    }
}
