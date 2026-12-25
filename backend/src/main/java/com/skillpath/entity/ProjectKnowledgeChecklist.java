package com.skillpath.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "project_knowledge_checklists")
public class ProjectKnowledgeChecklist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false, unique = true)
    private Project project;

    @Column(name = "understands_architecture", nullable = false)
    private boolean understandsArchitecture;

    @Column(name = "understands_frontend", nullable = false)
    private boolean understandsFrontend;

    @Column(name = "understands_backend", nullable = false)
    private boolean understandsBackend;

    @Column(name = "understands_database", nullable = false)
    private boolean understandsDatabase;

    @Column(name = "understands_api", nullable = false)
    private boolean understandsApi;

    @Column(name = "understands_auth", nullable = false)
    private boolean understandsAuth;

    @Column(name = "understands_error_handling", nullable = false)
    private boolean understandsErrorHandling;

    @Column(name = "understands_deployment", nullable = false)
    private boolean understandsDeployment;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }
    public boolean isUnderstandsArchitecture() { return understandsArchitecture; }
    public void setUnderstandsArchitecture(boolean understandsArchitecture) { this.understandsArchitecture = understandsArchitecture; }
    public boolean isUnderstandsFrontend() { return understandsFrontend; }
    public void setUnderstandsFrontend(boolean understandsFrontend) { this.understandsFrontend = understandsFrontend; }
    public boolean isUnderstandsBackend() { return understandsBackend; }
    public void setUnderstandsBackend(boolean understandsBackend) { this.understandsBackend = understandsBackend; }
    public boolean isUnderstandsDatabase() { return understandsDatabase; }
    public void setUnderstandsDatabase(boolean understandsDatabase) { this.understandsDatabase = understandsDatabase; }
    public boolean isUnderstandsApi() { return understandsApi; }
    public void setUnderstandsApi(boolean understandsApi) { this.understandsApi = understandsApi; }
    public boolean isUnderstandsAuth() { return understandsAuth; }
    public void setUnderstandsAuth(boolean understandsAuth) { this.understandsAuth = understandsAuth; }
    public boolean isUnderstandsErrorHandling() { return understandsErrorHandling; }
    public void setUnderstandsErrorHandling(boolean understandsErrorHandling) { this.understandsErrorHandling = understandsErrorHandling; }
    public boolean isUnderstandsDeployment() { return understandsDeployment; }
    public void setUnderstandsDeployment(boolean understandsDeployment) { this.understandsDeployment = understandsDeployment; }
}
