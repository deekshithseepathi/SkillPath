package com.skillpath.controller;

import com.skillpath.dto.AssessmentDtos.*;
import com.skillpath.service.AssessmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assessments")
public class AssessmentController {

    private final AssessmentService assessmentService;

    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @GetMapping
    public ResponseEntity<List<AssessmentCatalogItemDto>> getCatalog() {
        return ResponseEntity.ok(assessmentService.getCatalog());
    }

    @GetMapping("/questions")
    public ResponseEntity<List<QuestionDto>> getQuestions(
            @RequestParam String technology,
            @RequestParam String topic) {
        return ResponseEntity.ok(assessmentService.getQuestions(technology, topic));
    }

    @PostMapping("/submit")
    public ResponseEntity<AssessmentResultDto> submitAssessment(@Valid @RequestBody SubmitAssessmentRequest request) {
        return ResponseEntity.ok(assessmentService.submitAssessment(request));
    }

    @GetMapping("/history")
    public ResponseEntity<List<AssessmentHistoryItemDto>> getHistory() {
        return ResponseEntity.ok(assessmentService.getHistory());
    }

    @GetMapping("/weak-topics")
    public ResponseEntity<List<WeakTopicDto>> getWeakTopics() {
        return ResponseEntity.ok(assessmentService.getWeakTopics());
    }
}
