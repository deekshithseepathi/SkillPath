package com.skillpath.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "learning_topics")
public class LearningTopic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "learning_stage_id", nullable = false)
    private LearningStage learningStage;

    @Column(name = "topic_order", nullable = false)
    private int topicOrder;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "estimated_hours", nullable = false)
    private int estimatedHours = 3;

    @Column(name = "resource_summary", columnDefinition = "TEXT")
    private String resourceSummary;

    @ManyToMany
    @JoinTable(
            name = "topic_prerequisites",
            joinColumns = @JoinColumn(name = "topic_id"),
            inverseJoinColumns = @JoinColumn(name = "prerequisite_topic_id")
    )
    private Set<LearningTopic> prerequisites = new HashSet<>();

    public Long getId() { return id; }
    public LearningStage getLearningStage() { return learningStage; }
    public void setLearningStage(LearningStage learningStage) { this.learningStage = learningStage; }
    public int getTopicOrder() { return topicOrder; }
    public void setTopicOrder(int topicOrder) { this.topicOrder = topicOrder; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(int estimatedHours) { this.estimatedHours = estimatedHours; }
    public String getResourceSummary() { return resourceSummary; }
    public void setResourceSummary(String resourceSummary) { this.resourceSummary = resourceSummary; }
    public Set<LearningTopic> getPrerequisites() { return prerequisites; }
    public void setPrerequisites(Set<LearningTopic> prerequisites) { this.prerequisites = prerequisites; }
}
