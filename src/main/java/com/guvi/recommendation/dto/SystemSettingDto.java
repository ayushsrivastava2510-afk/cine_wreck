package com.guvi.recommendation.dto;

import com.guvi.recommendation.model.AlgorithmMode;

public class SystemSettingDto {
    private AlgorithmMode algorithmMode;
    private Double contentWeight;
    private Double collaborativeWeight;
    private Double similarityThreshold;
    private Integer topKRecommendations;
    private Integer minInteractionsRequired;

    public SystemSettingDto() {
    }

    public SystemSettingDto(AlgorithmMode algorithmMode, Double contentWeight, Double collaborativeWeight,
                            Double similarityThreshold, Integer topKRecommendations, Integer minInteractionsRequired) {
        this.algorithmMode = algorithmMode;
        this.contentWeight = contentWeight;
        this.collaborativeWeight = collaborativeWeight;
        this.similarityThreshold = similarityThreshold;
        this.topKRecommendations = topKRecommendations;
        this.minInteractionsRequired = minInteractionsRequired;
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
}
