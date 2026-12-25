package com.skillpath.service;

import com.skillpath.dto.ProjectDtos.*;
import com.skillpath.entity.*;
import com.skillpath.entity.Project.ExplainConfidence;
import com.skillpath.entity.Project.ProjectStatus;
import com.skillpath.exception.ResourceNotFoundException;
import com.skillpath.repository.ProjectRepository;
import com.skillpath.security.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Manages user projects, technologies, technical knowledge checklists,
 * and completed portfolio items with strict user ownership enforcement.
 */
@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final CurrentUserProvider currentUserProvider;

    public ProjectService(ProjectRepository projectRepository, CurrentUserProvider currentUserProvider) {
        this.projectRepository = projectRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getUserProjects(ProjectStatus status) {
        User user = currentUserProvider.getCurrentUser();
        return projectRepository.findByUserIdOrderByUpdatedAtDesc(user.getId())
                .stream()
                .filter(p -> status == null || p.getStatus() == status)
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) {
        User user = currentUserProvider.getCurrentUser();
        Project project = projectRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
        return toResponse(project);
    }

    @Transactional
    public ProjectResponse createProject(ProjectRequest request) {
        User user = currentUserProvider.getCurrentUser();
        Project project = new Project();
        project.setUser(user);
        applyRequest(project, request);
        return toResponse(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse updateProject(Long id, ProjectRequest request) {
        User user = currentUserProvider.getCurrentUser();
        Project project = projectRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
        applyRequest(project, request);
        return toResponse(projectRepository.save(project));
    }

    @Transactional
    public void deleteProject(Long id) {
        User user = currentUserProvider.getCurrentUser();
        Project project = projectRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
        projectRepository.delete(project);
    }

    private void applyRequest(Project project, ProjectRequest req) {
        project.setTitle(req.title().trim());
        project.setDescription(req.description().trim());
        project.setFeatures(req.features());
        project.setStatus(req.status() != null ? req.status() : ProjectStatus.PLANNING);
        project.setGithubUrl(req.githubUrl());
        project.setLiveUrl(req.liveUrl());
        project.setStartDate(req.startDate());
        project.setCompletionDate(req.completionDate());
        project.setCanExplainIndependently(
                req.canExplainIndependently() != null ? req.canExplainIndependently() : ExplainConfidence.PARTIALLY);

        project.getTechnologies().clear();
        if (req.technologies() != null) {
            for (String tech : req.technologies()) {
                if (tech != null && !tech.isBlank()) {
                    ProjectTechnology pt = new ProjectTechnology();
                    pt.setProject(project);
                    pt.setTechnologyName(tech.trim());
                    project.getTechnologies().add(pt);
                }
            }
        }

        ProjectKnowledgeChecklist checklist = project.getKnowledgeChecklist();
        if (checklist == null) {
            checklist = new ProjectKnowledgeChecklist();
            checklist.setProject(project);
            project.setKnowledgeChecklist(checklist);
        }
        if (req.knowledgeChecklist() != null) {
            KnowledgeChecklistDto dto = req.knowledgeChecklist();
            checklist.setUnderstandsArchitecture(dto.understandsArchitecture());
            checklist.setUnderstandsFrontend(dto.understandsFrontend());
            checklist.setUnderstandsBackend(dto.understandsBackend());
            checklist.setUnderstandsDatabase(dto.understandsDatabase());
            checklist.setUnderstandsApi(dto.understandsApi());
            checklist.setUnderstandsAuth(dto.understandsAuth());
            checklist.setUnderstandsErrorHandling(dto.understandsErrorHandling());
            checklist.setUnderstandsDeployment(dto.understandsDeployment());
        }
    }

    private ProjectResponse toResponse(Project p) {
        List<String> techs = p.getTechnologies().stream()
                .map(ProjectTechnology::getTechnologyName)
                .toList();

        ProjectKnowledgeChecklist kc = p.getKnowledgeChecklist();
        KnowledgeChecklistDto kcDto = kc == null
                ? new KnowledgeChecklistDto(false, false, false, false, false, false, false, false)
                : new KnowledgeChecklistDto(
                        kc.isUnderstandsArchitecture(),
                        kc.isUnderstandsFrontend(),
                        kc.isUnderstandsBackend(),
                        kc.isUnderstandsDatabase(),
                        kc.isUnderstandsApi(),
                        kc.isUnderstandsAuth(),
                        kc.isUnderstandsErrorHandling(),
                        kc.isUnderstandsDeployment()
                );

        int completed = 0;
        if (kcDto.understandsArchitecture()) completed++;
        if (kcDto.understandsFrontend()) completed++;
        if (kcDto.understandsBackend()) completed++;
        if (kcDto.understandsDatabase()) completed++;
        if (kcDto.understandsApi()) completed++;
        if (kcDto.understandsAuth()) completed++;
        if (kcDto.understandsErrorHandling()) completed++;
        if (kcDto.understandsDeployment()) completed++;

        return new ProjectResponse(
                p.getId(),
                p.getTitle(),
                p.getDescription(),
                p.getFeatures(),
                p.getStatus(),
                p.getGithubUrl(),
                p.getLiveUrl(),
                p.getStartDate(),
                p.getCompletionDate(),
                p.getCanExplainIndependently(),
                techs,
                kcDto,
                completed,
                8
        );
    }
}
