package com.skillpath.controller;

import com.skillpath.dto.LearningDtos.*;
import com.skillpath.service.LearningService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LearningController {

    private final LearningService learningService;

    public LearningController(LearningService learningService) {
        this.learningService = learningService;
    }

    @GetMapping("/learning-paths")
    public ResponseEntity<List<LearningPathSummaryDto>> getAllLearningPaths() {
        return ResponseEntity.ok(learningService.getAllLearningPaths());
    }

    @GetMapping("/learning-paths/{id}")
    public ResponseEntity<LearningPathDetailDto> getLearningPathDetail(@PathVariable Long id) {
        return ResponseEntity.ok(learningService.getLearningPathDetail(id));
    }

    @PostMapping("/learning-paths/{id}/enroll")
    public ResponseEntity<LearningPathDetailDto> enrollOrSwitchPath(@PathVariable Long id) {
        return ResponseEntity.ok(learningService.enrollOrSwitchPath(id));
    }

    @PutMapping("/topics/{id}/progress")
    public ResponseEntity<TopicDto> updateTopicProgress(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTopicProgressRequest request) {
        return ResponseEntity.ok(learningService.updateTopicProgress(id, request));
    }
}
