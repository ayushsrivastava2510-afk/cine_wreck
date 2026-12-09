package com.guvi.recommendation.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "recommendation_logs")
public class RecommendationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    private Double score;

    @Enumerated(EnumType.STRING)
    private AlgorithmMode algorithmUsed;

    @Column(length = 1000)
    private String recommendationReason;

    private Boolean clicked = false;

    private Boolean purchased = false;

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    public RecommendationLog() {
    }

    public RecommendationLog(User user, Product product, Double score, AlgorithmMode algorithmUsed, String recommendationReason) {
        this.user = user;
        this.product = product;
        this.score = score;
        this.algorithmUsed = algorithmUsed;
        this.recommendationReason = recommendationReason;
        this.clicked = false;
        this.purchased = false;
        this.timestamp = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public AlgorithmMode getAlgorithmUsed() {
        return algorithmUsed;
    }

    public void setAlgorithmUsed(AlgorithmMode algorithmUsed) {
        this.algorithmUsed = algorithmUsed;
    }

    public String getRecommendationReason() {
        return recommendationReason;
    }

    public void setRecommendationReason(String recommendationReason) {
        this.recommendationReason = recommendationReason;
    }

    public Boolean getClicked() {
        return clicked;
    }

    public void setClicked(Boolean clicked) {
        this.clicked = clicked;
    }

    public Boolean getPurchased() {
        return purchased;
    }

    public void setPurchased(Boolean purchased) {
        this.purchased = purchased;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
