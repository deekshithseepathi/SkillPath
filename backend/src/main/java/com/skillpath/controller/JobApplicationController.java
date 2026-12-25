package com.skillpath.controller;

import com.skillpath.dto.JobDtos.*;
import com.skillpath.entity.JobApplication.ApplicationStatus;
import com.skillpath.service.JobApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobApplicationController {

    private final JobApplicationService jobService;

    public JobApplicationController(JobApplicationService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public ResponseEntity<List<JobApplicationResponse>> getJobs(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(jobService.getApplications(search, status, sortDir));
    }

    @GetMapping("/stats")
    public ResponseEntity<JobSummaryStatsDto> getStats() {
        return ResponseEntity.ok(jobService.getSummaryStats());
    }

    @PostMapping
    public ResponseEntity<JobApplicationResponse> createJob(@Valid @RequestBody JobApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.createApplication(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobApplicationRequest request) {
        return ResponseEntity.ok(jobService.updateApplication(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJob(@PathVariable Long id) {
        jobService.deleteApplication(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/interviews")
    public ResponseEntity<JobApplicationResponse> addInterviewRecord(
            @PathVariable Long id,
            @Valid @RequestBody InterviewRecordRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.addInterviewRecord(id, request));
    }
}
