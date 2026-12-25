package com.skillpath.service;

import com.skillpath.dto.JobDtos.*;
import com.skillpath.entity.InterviewRecord;
import com.skillpath.entity.JobApplication;
import com.skillpath.entity.JobApplication.ApplicationStatus;
import com.skillpath.entity.User;
import com.skillpath.exception.ResourceNotFoundException;
import com.skillpath.repository.JobApplicationRepository;
import com.skillpath.security.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/**
 * Manages user-scoped job applications, interview round logs, and search/filter/sort queries.
 */
@Service
public class JobApplicationService {

    private final JobApplicationRepository jobRepository;
    private final CurrentUserProvider currentUserProvider;

    public JobApplicationService(JobApplicationRepository jobRepository, CurrentUserProvider currentUserProvider) {
        this.jobRepository = jobRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public List<JobApplicationResponse> getApplications(String search, ApplicationStatus status, String sortDir) {
        User user = currentUserProvider.getCurrentUser();
        List<JobApplication> list = jobRepository.findByUserIdOrderByApplicationDateDesc(user.getId());

        Comparator<JobApplication> cmp = Comparator.comparing(JobApplication::getApplicationDate);
        if (!"asc".equalsIgnoreCase(sortDir)) {
            cmp = cmp.reversed();
        }

        String q = search != null ? search.trim().toLowerCase() : "";

        return list.stream()
                .filter(j -> status == null || j.getStatus() == status)
                .filter(j -> q.isEmpty()
                        || j.getCompanyName().toLowerCase().contains(q)
                        || j.getJobRole().toLowerCase().contains(q)
                        || (j.getRequiredSkills() != null && j.getRequiredSkills().toLowerCase().contains(q)))
                .sorted(cmp)
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public JobSummaryStatsDto getSummaryStats() {
        User user = currentUserProvider.getCurrentUser();
        List<JobApplication> list = jobRepository.findByUserIdOrderByApplicationDateDesc(user.getId());
        long total = list.size();
        long submitted = list.stream().filter(j -> j.getStatus() != ApplicationStatus.INTERESTED).count();
        long interviews = list.stream().filter(j -> j.getStatus() == ApplicationStatus.INTERVIEW_SCHEDULED).count();
        long offers = list.stream().filter(j -> j.getStatus() == ApplicationStatus.SELECTED).count();
        long rejected = list.stream().filter(j -> j.getStatus() == ApplicationStatus.REJECTED).count();
        return new JobSummaryStatsDto(total, submitted, interviews, offers, rejected);
    }

    @Transactional
    public JobApplicationResponse createApplication(JobApplicationRequest request) {
        User user = currentUserProvider.getCurrentUser();
        JobApplication job = new JobApplication();
        job.setUser(user);
        applyRequest(job, request);
        return toResponse(jobRepository.save(job));
    }

    @Transactional
    public JobApplicationResponse updateApplication(Long id, JobApplicationRequest request) {
        User user = currentUserProvider.getCurrentUser();
        JobApplication job = jobRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Job application not found: " + id));
        applyRequest(job, request);
        return toResponse(jobRepository.save(job));
    }

    @Transactional
    public void deleteApplication(Long id) {
        User user = currentUserProvider.getCurrentUser();
        JobApplication job = jobRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Job application not found: " + id));
        jobRepository.delete(job);
    }

    @Transactional
    public JobApplicationResponse addInterviewRecord(Long jobId, InterviewRecordRequest request) {
        User user = currentUserProvider.getCurrentUser();
        JobApplication job = jobRepository.findByIdAndUserId(jobId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Job application not found: " + jobId));

        InterviewRecord record = new InterviewRecord();
        record.setJobApplication(job);
        record.setRoundName(request.roundName().trim());
        record.setInterviewDate(request.interviewDate());
        record.setQuestionsAsked(request.questionsAsked());
        record.setExperienceNotes(request.experienceNotes());
        record.setOutcome(request.outcome());
        job.getInterviewRecords().add(record);

        return toResponse(jobRepository.save(job));
    }

    private void applyRequest(JobApplication job, JobApplicationRequest req) {
        job.setCompanyName(req.companyName().trim());
        job.setJobRole(req.jobRole().trim());
        job.setJobDescription(req.jobDescription());
        job.setJobLocation(req.jobLocation());
        job.setJobType(req.jobType());
        job.setRequiredSkills(req.requiredSkills());
        job.setApplicationDate(req.applicationDate());
        job.setApplicationLink(req.applicationLink());
        job.setRecruiterContact(req.recruiterContact());
        job.setNotes(req.notes());
        job.setInterviewDate(req.interviewDate());
        job.setFollowUpDate(req.followUpDate());
        job.setStatus(req.status() != null ? req.status() : ApplicationStatus.APPLIED);
    }

    private JobApplicationResponse toResponse(JobApplication j) {
        List<InterviewRecordResponse> records = j.getInterviewRecords().stream()
                .map(r -> new InterviewRecordResponse(
                        r.getId(),
                        r.getRoundName(),
                        r.getInterviewDate(),
                        r.getQuestionsAsked(),
                        r.getExperienceNotes(),
                        r.getOutcome()
                ))
                .toList();

        return new JobApplicationResponse(
                j.getId(),
                j.getCompanyName(),
                j.getJobRole(),
                j.getJobDescription(),
                j.getJobLocation(),
                j.getJobType(),
                j.getRequiredSkills(),
                j.getApplicationDate(),
                j.getApplicationLink(),
                j.getRecruiterContact(),
                j.getNotes(),
                j.getInterviewDate(),
                j.getFollowUpDate(),
                j.getStatus(),
                records
        );
    }
}
