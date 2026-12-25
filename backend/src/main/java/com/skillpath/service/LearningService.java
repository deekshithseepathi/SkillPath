package com.skillpath.service;

import com.skillpath.dto.LearningDtos.*;
import com.skillpath.entity.*;
import com.skillpath.entity.UserTopicProgress.Status;
import com.skillpath.exception.BadRequestException;
import com.skillpath.exception.ResourceNotFoundException;
import com.skillpath.repository.*;
import com.skillpath.security.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages personalized career learning paths, enrollments, prerequisite checks,
 * and persistent user topic progress.
 */
@Service
public class LearningService {

    private final LearningPathRepository learningPathRepository;
    private final LearningTopicRepository learningTopicRepository;
    private final UserLearningPathRepository userLearningPathRepository;
    private final UserTopicProgressRepository userTopicProgressRepository;
    private final LearningActivityLogRepository activityLogRepository;
    private final CurrentUserProvider currentUserProvider;

    public LearningService(
            LearningPathRepository learningPathRepository,
            LearningTopicRepository learningTopicRepository,
            UserLearningPathRepository userLearningPathRepository,
            UserTopicProgressRepository userTopicProgressRepository,
            LearningActivityLogRepository activityLogRepository,
            CurrentUserProvider currentUserProvider) {
        this.learningPathRepository = learningPathRepository;
        this.learningTopicRepository = learningTopicRepository;
        this.userLearningPathRepository = userLearningPathRepository;
        this.userTopicProgressRepository = userTopicProgressRepository;
        this.activityLogRepository = activityLogRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public List<LearningPathSummaryDto> getAllLearningPaths() {
        User user = currentUserProvider.getCurrentUser();
        List<LearningPath> paths = learningPathRepository.findAll();
        Map<Long, UserLearningPath> enrollments = userLearningPathRepository.findByUserId(user.getId())
                .stream()
                .collect(Collectors.toMap(ulp -> ulp.getLearningPath().getId(), ulp -> ulp));

        Map<Long, Status> progressMap = loadProgressMap(user.getId());

        return paths.stream().map(path -> {
            int totalTopics = path.getStages().stream().mapToInt(s -> s.getTopics().size()).sum();
            int completedTopics = (int) path.getStages().stream()
                    .flatMap(s -> s.getTopics().stream())
                    .filter(t -> progressMap.getOrDefault(t.getId(), Status.NOT_STARTED) == Status.COMPLETED)
                    .count();
            double pct = totalTopics == 0 ? 0.0 : roundTwo((completedTopics * 100.0) / totalTopics);
            UserLearningPath ulp = enrollments.get(path.getId());

            return new LearningPathSummaryDto(
                    path.getId(),
                    path.getSlug(),
                    path.getTitle(),
                    path.getDescription(),
                    path.getDifficultyLevel(),
                    path.getEstimatedWeeks(),
                    path.getStages().size(),
                    totalTopics,
                    completedTopics,
                    pct,
                    ulp != null,
                    ulp != null && ulp.isActive()
            );
        }).toList();
    }

    @Transactional(readOnly = true)
    public LearningPathDetailDto getLearningPathDetail(Long pathId) {
        User user = currentUserProvider.getCurrentUser();
        LearningPath path = learningPathRepository.findById(pathId)
                .orElseThrow(() -> new ResourceNotFoundException("Learning path not found: " + pathId));

        Optional<UserLearningPath> enrollment = userLearningPathRepository
                .findByUserIdAndLearningPathId(user.getId(), pathId);

        Map<Long, UserTopicProgress> progressByTopic = userTopicProgressRepository.findByUserId(user.getId())
                .stream()
                .collect(Collectors.toMap(p -> p.getTopic().getId(), p -> p));

        int totalTopics = 0;
        int totalCompleted = 0;
        List<StageDto> stageDtos = new ArrayList<>();

        for (LearningStage stage : path.getStages()) {
            int stageCompleted = 0;
            List<TopicDto> topicDtos = new ArrayList<>();

            for (LearningTopic topic : stage.getTopics()) {
                totalTopics++;
                UserTopicProgress progress = progressByTopic.get(topic.getId());
                Status status = progress != null ? progress.getStatus() : Status.NOT_STARTED;
                if (status == Status.COMPLETED) {
                    stageCompleted++;
                    totalCompleted++;
                }

                List<PrerequisiteDto> prereqDtos = topic.getPrerequisites().stream()
                        .map(pr -> {
                            UserTopicProgress prProg = progressByTopic.get(pr.getId());
                            boolean done = prProg != null && prProg.getStatus() == Status.COMPLETED;
                            return new PrerequisiteDto(pr.getId(), pr.getTitle(), done);
                        })
                        .toList();

                boolean unlocked = prereqDtos.stream().allMatch(PrerequisiteDto::completed);

                topicDtos.add(new TopicDto(
                        topic.getId(),
                        topic.getTopicOrder(),
                        topic.getTitle(),
                        topic.getDescription(),
                        topic.getEstimatedHours(),
                        topic.getResourceSummary(),
                        status,
                        unlocked,
                        progress != null ? progress.getNotes() : null,
                        prereqDtos
                ));
            }

            stageDtos.add(new StageDto(
                    stage.getId(),
                    stage.getStageOrder(),
                    stage.getTitle(),
                    stage.getDescription(),
                    stage.getEstimatedHours(),
                    stageCompleted,
                    stage.getTopics().size(),
                    topicDtos
            ));
        }

        double pct = totalTopics == 0 ? 0.0 : roundTwo((totalCompleted * 100.0) / totalTopics);

        return new LearningPathDetailDto(
                path.getId(),
                path.getSlug(),
                path.getTitle(),
                path.getDescription(),
                path.getDifficultyLevel(),
                path.getEstimatedWeeks(),
                enrollment.isPresent(),
                enrollment.map(UserLearningPath::isActive).orElse(false),
                totalCompleted,
                totalTopics,
                pct,
                stageDtos
        );
    }

    @Transactional
    public LearningPathDetailDto enrollOrSwitchPath(Long pathId) {
        User user = currentUserProvider.getCurrentUser();
        LearningPath path = learningPathRepository.findById(pathId)
                .orElseThrow(() -> new ResourceNotFoundException("Learning path not found: " + pathId));

        List<UserLearningPath> userPaths = userLearningPathRepository.findByUserId(user.getId());
        for (UserLearningPath existing : userPaths) {
            existing.setActive(existing.getLearningPath().getId().equals(pathId));
        }
        userLearningPathRepository.saveAll(userPaths);

        UserLearningPath target = userLearningPathRepository
                .findByUserIdAndLearningPathId(user.getId(), pathId)
                .orElseGet(() -> {
                    UserLearningPath ulp = new UserLearningPath();
                    ulp.setUser(user);
                    ulp.setLearningPath(path);
                    ulp.setActive(true);
                    return ulp;
                });
        target.setActive(true);
        userLearningPathRepository.save(target);

        return getLearningPathDetail(pathId);
    }

    @Transactional
    public TopicDto updateTopicProgress(Long topicId, UpdateTopicProgressRequest request) {
        User user = currentUserProvider.getCurrentUser();
        LearningTopic topic = learningTopicRepository.findById(topicId)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found: " + topicId));

        Map<Long, Status> progressMap = loadProgressMap(user.getId());

        // Enforce prerequisites when starting or completing an advanced topic
        if (request.status() == Status.IN_PROGRESS || request.status() == Status.COMPLETED) {
            List<String> missingPrereqs = topic.getPrerequisites().stream()
                    .filter(pr -> progressMap.getOrDefault(pr.getId(), Status.NOT_STARTED) != Status.COMPLETED)
                    .map(LearningTopic::getTitle)
                    .toList();
            if (!missingPrereqs.isEmpty()) {
                throw new BadRequestException(
                        "Complete prerequisites first: " + String.join(", ", missingPrereqs));
            }
        }

        UserTopicProgress progress = userTopicProgressRepository
                .findByUserIdAndTopicId(user.getId(), topicId)
                .orElseGet(() -> {
                    UserTopicProgress p = new UserTopicProgress();
                    p.setUser(user);
                    p.setTopic(topic);
                    return p;
                });

        progress.setStatus(request.status());
        if (request.notes() != null) {
            progress.setNotes(request.notes());
        }
        if (request.status() == Status.COMPLETED) {
            progress.setCompletedAt(Instant.now());
        } else {
            progress.setCompletedAt(null);
        }

        UserTopicProgress saved = userTopicProgressRepository.save(progress);

        // Log learning activity for weekly analytics
        if (request.status() == Status.IN_PROGRESS || request.status() == Status.COMPLETED) {
            LearningActivityLog log = new LearningActivityLog();
            log.setUser(user);
            log.setActivityType(request.status() == Status.COMPLETED ? "TOPIC_COMPLETED" : "TOPIC_STUDIED");
            log.setDescription(request.status().name() + ": " + topic.getTitle());
            log.setActivityDate(LocalDate.now());
            log.setDurationMinutes(request.durationMinutes() != null && request.durationMinutes() > 0
                    ? request.durationMinutes()
                    : (request.status() == Status.COMPLETED ? 45 : 25));
            activityLogRepository.save(log);
        }

        List<PrerequisiteDto> prereqDtos = topic.getPrerequisites().stream()
                .map(pr -> new PrerequisiteDto(
                        pr.getId(),
                        pr.getTitle(),
                        progressMap.getOrDefault(pr.getId(), Status.NOT_STARTED) == Status.COMPLETED))
                .toList();

        return new TopicDto(
                topic.getId(),
                topic.getTopicOrder(),
                topic.getTitle(),
                topic.getDescription(),
                topic.getEstimatedHours(),
                topic.getResourceSummary(),
                saved.getStatus(),
                true,
                saved.getNotes(),
                prereqDtos
        );
    }

    private Map<Long, Status> loadProgressMap(Long userId) {
        return userTopicProgressRepository.findByUserId(userId)
                .stream()
                .collect(Collectors.toMap(p -> p.getTopic().getId(), UserTopicProgress::getStatus));
    }

    private double roundTwo(double val) {
        return Math.round(val * 100.0) / 100.0;
    }
}
