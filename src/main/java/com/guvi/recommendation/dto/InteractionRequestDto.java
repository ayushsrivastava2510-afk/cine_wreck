package com.guvi.recommendation.dto;

import com.guvi.recommendation.model.InteractionType;

public class InteractionRequestDto {
    private Long userId;
    private Long productId;
    private InteractionType interactionType;
    private Double ratingValue;

    public InteractionRequestDto() {
    }

    public InteractionRequestDto(Long userId, Long productId, InteractionType interactionType, Double ratingValue) {
        this.userId = userId;
        this.productId = productId;
        this.interactionType = interactionType;
        this.ratingValue = ratingValue;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public InteractionType getInteractionType() {
        return interactionType;
    }

    public void setInteractionType(InteractionType interactionType) {
        this.interactionType = interactionType;
    }

    public Double getRatingValue() {
        return ratingValue;
    }

    public void setRatingValue(Double ratingValue) {
        this.ratingValue = ratingValue;
    }
}
    