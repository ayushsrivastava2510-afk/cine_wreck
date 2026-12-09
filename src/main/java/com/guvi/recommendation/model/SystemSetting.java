package com.guvi.recommendation.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_settings")
public class SystemSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlgorithmMode algorithmMode = AlgorithmMode.HYBRID;

    @Column(nullable = false)
    private Double contentWeight = 0.50;

    @Column(nullable = false)
    private Double collaborativeWeight = 0.50;

    @Column(nullable = false)
    private Double similarityThreshold = 0.15;

    @Column(nullable = false)
    private Integer topKRecommendations = 6;

    @Column(nullable = false)
    private Integer minInteractionsRequired = 2;

    private String coldStartStrategy = "HYBRID_PREFERENCE_POPULAR";

    private LocalDateTime lastUpdated = LocalDateTime.now();

    public SystemSetting() {
    }

    public SystemSetting(AlgorithmMode algorithmMode, Double contentWeight, Double collaborativeWeight, Double similarityThreshold, Integer topKRecommendations, Integer minInteractionsRequired) {
        this.algorithmMode = algorithmMode;
        this.contentWeight = contentWeight;
        this.collaborativeWeight = collaborativeWeight;
        this.similarityThreshold = similarityThreshold;
        this.topKRecommendations = topKRecommendations;
        this.minInteractionsRequired = minInteractionsRequired;
        this.coldStartStrategy = "HYBRID_PREFERENCE_POPULAR";
        this.lastUpdated = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AlgorithmMode getAlgorithmMode() {
        return algorithmMode;
    }

    public void setAlgorithmMode(AlgorithmMode algorithmMode) {
        this.algorithmMode = algorithmMode;
    }

    public Double getContentWeight() {
        return contentWeight;
    }

    public void setContentWeight(Double contentWeight) {
        this.contentWeight = contentWeight;
    }

    public Double getCollaborativeWeight() {
        return collaborativeWeight;
    }

    public void setCollaborativeWeight(Double collaborativeWeight) {
        this.collaborativeWeight = collaborativeWeight;
    }

    public Double getSimilarityThreshold() {
        return similarityThreshold;
    }

    public void setSimilarityThreshold(Double similarityThreshold) {
        this.similarityThreshold = similarityThreshold;
    }

    public Integer getTopKRecommendations() {
        return topKRecommendations;
    }

    public void setTopKRecommendations(Integer topKRecommendations) {
        this.topKRecommendations = topKRecommendations;
    }

    public Integer getMinInteractionsRequired() {
        return minInteractionsRequired;
    }

    public void setMinInteractionsRequired(Integer minInteractionsRequired) {
        this.minInteractionsRequired = minInteractionsRequired;
    }

    public String getColdStartStrategy() {
        return coldStartStrategy;
    }

    public void setColdStartStrategy(String coldStartStrategy) {
        this.coldStartStrategy = coldStartStrategy;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
