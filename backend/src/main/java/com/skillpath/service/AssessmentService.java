package com.skillpath.service;

import com.skillpath.dto.AssessmentDtos.*;
import com.skillpath.entity.*;
import com.skillpath.exception.BadRequestException;
import com.skillpath.repository.AssessmentAttemptRepository;
import com.skillpath.repository.LearningActivityLogRepository;
import com.skillpath.repository.QuestionRepository;
import com.skillpath.security.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Handles skill assessment catalog, MCQ evaluation, score calculation,
 * performance classification, and weak-topic identification.
 */
@Service
public class AssessmentService {

    private final QuestionRepository questionRepository;
    private final AssessmentAttemptRepository attemptRepository;
    private final LearningActivityLogRepository activityLogRepository;
    private final CurrentUserProvider currentUserProvider;

    public AssessmentService(
            QuestionRepository questionRepository,
            AssessmentAttemptRepository attemptRepository,
            LearningActivityLogRepository activityLogRepository,
            CurrentUserProvider currentUserProvider) {
        this.questionRepository = questionRepository;
        this.attemptRepository = attemptRepository;
        this.activityLogRepository = activityLogRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public List<AssessmentCatalogItemDto> getCatalog() {
        List<Object[]> rows = questionRepository.findDistinctTechnologyTopics();
        Map<String, List<String>> grouped = new LinkedHashMap<>();
        for (Object[] row : rows) {
            String tech = (String) row[0];
            String topic = (String) row[1];
            grouped.computeIfAbsent(tech, k -> new ArrayList<>()).add(topic);
        }
        return grouped.entrySet().stream()
                .map(e -> new AssessmentCatalogItemDto(e.getKey(), e.getValue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<QuestionDto> getQuestions(String technology, String topic) {
        List<Question> questions = questionRepository
                .findByTechnologyIgnoreCaseAndTopicIgnoreCase(technology.trim(), topic.trim());
        if (questions.isEmpty()) {
            throw new BadRequestException("No assessment questions found for " + technology + " - " + topic);
        }
        return questions.stream()
                .map(q -> new QuestionDto(
                        q.getId(),
                        q.getTechnology(),
                        q.getTopic(),
                        q.getDifficultyLevel().name(),
                        q.getQuestionText(),
                        q.getOptions().stream()
                                .map(o -> new OptionDto(o.getId(), o.getOptionLabel(), o.getOptionText()))
                                .toList()
                ))
                .toList();
    }

    @Transactional
    public AssessmentResultDto submitAssessment(SubmitAssessmentRequest request) {
        User user = currentUserProvider.getCurrentUser();
        List<Question> questions = questionRepository
                .findByTechnologyIgnoreCaseAndTopicIgnoreCase(request.technology().trim(), request.topic().trim());

        if (questions.isEmpty()) {
            throw new BadRequestException("Invalid technology or topic for assessment");
        }

        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        Map<Long, Long> submittedMap = new HashMap<>();
        for (AnswerSubmissionDto ans : request.answers()) {
            submittedMap.put(ans.questionId(), ans.selectedOptionId());
        }

        AssessmentAttempt attempt = new AssessmentAttempt();
        attempt.setUser(user);
        attempt.setTechnology(questions.get(0).getTechnology());
        attempt.setTopic(questions.get(0).getTopic());
        attempt.setTotalQuestions(questions.size());

        int correctCount = 0;
        List<QuestionResultDto> detailDtos = new ArrayList<>();

        for (Question q : questions) {
            Long selectedId = submittedMap.get(q.getId());
            QuestionOption selectedOpt = q.getOptions().stream()
                    .filter(o -> o.getId().equals(selectedId))
                    .findFirst()
                    .orElse(null);

            QuestionOption correctOpt = q.getOptions().stream()
                    .filter(QuestionOption::isCorrect)
                    .findFirst()
                    .orElseThrow();

            boolean isCorrect = selectedOpt != null && selectedOpt.isCorrect();
            if (isCorrect) {
                correctCount++;
            }

            AssessmentAnswer answerEntity = new AssessmentAnswer();
            answerEntity.setAttempt(attempt);
            answerEntity.setQuestion(q);
            answerEntity.setSelectedOption(selectedOpt);
            answerEntity.setCorrect(isCorrect);
            attempt.getAnswers().add(answerEntity);

            detailDtos.add(new QuestionResultDto(
                    q.getId(),
                    q.getQuestionText(),
                    selectedOpt != null ? selectedOpt.getId() : null,
                    selectedOpt != null ? selectedOpt.getOptionText() : "Not answered",
                    correctOpt.getId(),
                    correctOpt.getOptionText(),
                    isCorrect,
                    q.getExplanation()
            ));
        }

        double pct = Math.round((correctCount * 100.0 / questions.size()) * 100.0) / 100.0;
        String level = classifyPerformance(pct);

        attempt.setCorrectAnswers(correctCount);
        attempt.setScorePercentage(pct);
        attempt.setPerformanceLevel(level);
        AssessmentAttempt saved = attemptRepository.save(attempt);

        LearningActivityLog log = new LearningActivityLog();
        log.setUser(user);
        log.setActivityType("ASSESSMENT_TAKEN");
        log.setDescription("Assessment: " + saved.getTechnology() + " - " + saved.getTopic() + " (" + pct + "%)");
        log.setActivityDate(LocalDate.now());
        log.setDurationMinutes(20);
        activityLogRepository.save(log);

        return new AssessmentResultDto(
                saved.getId(),
                saved.getTechnology(),
                saved.getTopic(),
                saved.getTotalQuestions(),
                saved.getCorrectAnswers(),
                saved.getScorePercentage(),
                saved.getPerformanceLevel(),
                buildRecommendation(saved.getTechnology(), saved.getTopic(), pct),
                saved.getCreatedAt(),
                detailDtos
        );
    }

    @Transactional(readOnly = true)
    public List<AssessmentHistoryItemDto> getHistory() {
        User user = currentUserProvider.getCurrentUser();
        return attemptRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(a -> new AssessmentHistoryItemDto(
                        a.getId(),
                        a.getTechnology(),
                        a.getTopic(),
                        a.getTotalQuestions(),
                        a.getCorrectAnswers(),
                        a.getScorePercentage(),
                        a.getPerformanceLevel(),
                        a.getCreatedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WeakTopicDto> getWeakTopics() {
        User user = currentUserProvider.getCurrentUser();
        return computeWeakTopics(attemptRepository.findByUserIdOrderByCreatedAtDesc(user.getId()));
    }

    public List<WeakTopicDto> computeWeakTopics(List<AssessmentAttempt> attempts) {
        Map<String, List<AssessmentAttempt>> byTechTopic = attempts.stream()
                .collect(Collectors.groupingBy(a -> a.getTechnology() + "::" + a.getTopic()));

        return byTechTopic.values().stream()
                .map(list -> {
                    String tech = list.get(0).getTechnology();
                    String topic = list.get(0).getTopic();
                    double avg = list.stream().mapToDouble(AssessmentAttempt::getScorePercentage).average().orElse(0.0);
                    double roundedAvg = Math.round(avg * 100.0) / 100.0;
                    return new WeakTopicDto(
                            tech,
                            topic,
                            roundedAvg,
                            list.size(),
                            buildRecommendation(tech, topic, roundedAvg)
                    );
                })
                .filter(w -> w.averageScore() < 70.0)
                .sorted(Comparator.comparingDouble(WeakTopicDto::averageScore))
                .toList();
    }

    public static String classifyPerformance(double pct) {
        if (pct >= 90.0) return "Excellent";
        if (pct >= 75.0) return "Good";
        if (pct >= 50.0) return "Needs practice";
        return "Needs revision";
    }

    private String buildRecommendation(String technology, String topic, double pct) {
        if (pct >= 90.0) {
            return "Great mastery in " + technology + " " + topic + ". You are ready for interview-level problems.";
        }
        if (pct >= 75.0) {
            return "Solid understanding of " + technology + " " + topic + ". Review edge cases to reach 90%+.";
        }
        return "Your performance in " + technology + " " + topic + " needs improvement. Revise " + topic.toLowerCase() + " and take another assessment.";
    }
}
