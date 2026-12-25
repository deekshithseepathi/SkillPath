package com.skillpath;

import com.skillpath.dto.AssessmentDtos.*;
import com.skillpath.dto.LearningDtos.LearningPathDetailDto;
import com.skillpath.dto.LearningDtos.TopicDto;
import com.skillpath.dto.LearningDtos.UpdateTopicProgressRequest;
import com.skillpath.entity.UserTopicProgress.Status;
import com.skillpath.exception.BadRequestException;
import com.skillpath.repository.LearningPathRepository;
import com.skillpath.service.AssessmentService;
import com.skillpath.service.LearningService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class LearningAndAssessmentServiceTest {

    @Autowired
    private LearningService learningService;

    @Autowired
    private LearningPathRepository learningPathRepository;

    @Autowired
    private AssessmentService assessmentService;

    @Autowired
    private com.skillpath.service.AuthService authService;

    @Test
    void performanceClassificationThresholdsMatchSpec() {
        assertEquals("Excellent", AssessmentService.classifyPerformance(95.0));
        assertEquals("Good", AssessmentService.classifyPerformance(80.0));
        assertEquals("Needs practice", AssessmentService.classifyPerformance(60.0));
        assertEquals("Needs revision", AssessmentService.classifyPerformance(40.0));
    }

    @Test
    @WithMockUser(username = "learner@example.com")
    void cannotCompleteTopicBeforePrerequisite() {
        try {
            authService.register(new com.skillpath.dto.AuthDtos.RegisterRequest(
                    "Learner", "learner@example.com", "Password123!", "Java Full Stack Developer"));
        } catch (Exception ignored) {}

        Long pathId = learningPathRepository.findBySlug("java-full-stack").orElseThrow().getId();
        LearningPathDetailDto detail = learningService.getLearningPathDetail(pathId);
        TopicDto secondTopic = detail.stages().get(0).topics().get(1);

        assertFalse(secondTopic.unlocked(), "Second topic should be locked until first topic is completed");
        assertThrows(BadRequestException.class, () ->
                learningService.updateTopicProgress(
                        secondTopic.id(),
                        new UpdateTopicProgressRequest(Status.COMPLETED, null, 30)));
    }
}
