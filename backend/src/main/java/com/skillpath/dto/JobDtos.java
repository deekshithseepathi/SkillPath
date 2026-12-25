package com.skillpath.dto;

import com.skillpath.entity.JobApplication.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public class JobDtos {

    public record InterviewRecordRequest(
            @NotBlank(message = "Round name is required")
            @Size(max = 120)
            String roundName,

            @NotNull(message = "Interview date is required")
            LocalDate interviewDate,

            String questionsAsked,
            String experienceNotes,
            String outcome
    ) {}

    public record InterviewRecordResponse(
            Long id,
            String roundName,
            LocalDate interviewDate,
            String questionsAsked,
            String experienceNotes,
            String outcome
    ) {}

    public record JobApplicationRequest(
            @NotBlank(message = "Company name is required")
            @Size(max = 150)
            String companyName,

            @NotBlank(message = "Job role is required")
            @Size(max = 150)
            String jobRole,

            String jobDescription,
            String jobLocation,
            String jobType,
            String requiredSkills,

            @NotNull(message = "Application date is required")
            LocalDate applicationDate,

            String applicationLink,
            String recruiterContact,
            String notes,
            LocalDate interviewDate,
            LocalDate followUpDate,
            ApplicationStatus status
    ) {}

    public record JobApplicationResponse(
            Long id,
            String companyName,
            String jobRole,
            String jobDescription,
            String jobLocation,
            String jobType,
            String requiredSkills,
            LocalDate applicationDate,
            String applicationLink,
            String recruiterContact,
            String notes,
            LocalDate interviewDate,
            LocalDate followUpDate,
            ApplicationStatus status,
            List<InterviewRecordResponse> interviewRecords
    ) {}

    public record JobSummaryStatsDto(
            long totalApplications,
            long submittedApplications,
            long interviewsScheduled,
            long offersReceived,
            long rejectedApplications
    ) {}
}
