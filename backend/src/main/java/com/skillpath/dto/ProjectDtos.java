package com.skillpath.dto;

import com.skillpath.entity.Project.ExplainConfidence;
import com.skillpath.entity.Project.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public class ProjectDtos {

    public record KnowledgeChecklistDto(
            boolean understandsArchitecture,
            boolean understandsFrontend,
            boolean understandsBackend,
            boolean understandsDatabase,
            boolean understandsApi,
            boolean understandsAuth,
            boolean understandsErrorHandling,
            boolean understandsDeployment
    ) {}

    public record ProjectRequest(
            @NotBlank(message = "Project title is required")
            @Size(max = 150)
            String title,

            @NotBlank(message = "Project description is required")
            String description,

            String features,
            ProjectStatus status,

            @Size(max = 300)
            String githubUrl,

            @Size(max = 300)
            String liveUrl,

            LocalDate startDate,
            LocalDate completionDate,
            ExplainConfidence canExplainIndependently,
            List<String> technologies,
            KnowledgeChecklistDto knowledgeChecklist
    ) {}

    public record ProjectResponse(
            Long id,
            String title,
            String description,
            String features,
            ProjectStatus status,
            String githubUrl,
            String liveUrl,
            LocalDate startDate,
            LocalDate completionDate,
            ExplainConfidence canExplainIndependently,
            List<String> technologies,
            KnowledgeChecklistDto knowledgeChecklist,
            int checklistCompletedCount,
            int checklistTotalCount
    ) {}
}
