package com.guvi.recommendation.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_preferences")
public class UserPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private String preferredMediaType = "ALL"; // ALL, MOVIE, WEB_SERIES

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_preferred_categories", joinColumns = @JoinColumn(name = "preference_id"))
    @Column(name = "category")
    private List<String> preferredCategories = new ArrayList<>(); // Genres

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_preferred_eras", joinColumns = @JoinColumn(name = "preference_id"))
    @Column(name = "era")
    private List<String> preferredEras = new ArrayList<>(); // 2020s, 2010s, 2000s, 1990s

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_preferred_countries", joinColumns = @JoinColumn(name = "preference_id"))
    @Column(name = "country")
    private List<String> preferredCountries = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_preferred_languages", joinColumns = @JoinColumn(name = "preference_id"))
    @Column(name = "language")
    private List<String> preferredLanguages = new ArrayList<>();

    private String preferredDuration = "ANY"; // ANY, SHORT, MEDIUM, LONG

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_preferred_tags", joinColumns = @JoinColumn(name = "preference_id"))
    @Column(name = "tag")
    private List<String> preferredTags = new ArrayList<>();

    private Double maxPrice = 5000.0;

    private Double minRating = 7.0;

    private LocalDateTime lastUpdated = LocalDateTime.now();

    public UserPreference() {
    }

    public UserPreference(User user, String preferredMediaType, List<String> preferredCategories,
                          List<String> preferredEras, List<String> preferredCountries,
                          List<String> preferredLanguages, String preferredDuration, Double minRating) {
        this.user = user;
        this.preferredMediaType = preferredMediaType != null ? preferredMediaType : "ALL";
        this.preferredCategories = preferredCategories != null ? preferredCategories : new ArrayList<>();
        this.preferredEras = preferredEras != null ? preferredEras : new ArrayList<>();
        this.preferredCountries = preferredCountries != null ? preferredCountries : new ArrayList<>();
        this.preferredLanguages = preferredLanguages != null ? preferredLanguages : new ArrayList<>();
        this.preferredDuration = preferredDuration != null ? preferredDuration : "ANY";
        this.preferredTags = new ArrayList<>();
        this.minRating = minRating != null ? minRating : 7.0;
        this.lastUpdated = LocalDateTime.now();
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

    public String getPreferredMediaType() {
        return preferredMediaType;
    }

    public void setPreferredMediaType(String preferredMediaType) {
        this.preferredMediaType = preferredMediaType;
    }

    public List<String> getPreferredCategories() {
        return preferredCategories;
    }

    public void setPreferredCategories(List<String> preferredCategories) {
        this.preferredCategories = preferredCategories;
    }

    public List<String> getPreferredEras() {
        return preferredEras;
    }

    public void setPreferredEras(List<String> preferredEras) {
        this.preferredEras = preferredEras;
    }

    public List<String> getPreferredCountries() {
        return preferredCountries;
    }

    public void setPreferredCountries(List<String> preferredCountries) {
        this.preferredCountries = preferredCountries;
    }

    public List<String> getPreferredLanguages() {
        return preferredLanguages;
    }

    public void setPreferredLanguages(List<String> preferredLanguages) {
        this.preferredLanguages = preferredLanguages;
    }

    public String getPreferredDuration() {
        return preferredDuration;
    }

    public void setPreferredDuration(String preferredDuration) {
        this.preferredDuration = preferredDuration;
    }

    public List<String> getPreferredTags() {
        return preferredTags;
    }

    public void setPreferredTags(List<String> preferredTags) {
        this.preferredTags = preferredTags;
    }

    public Double getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(Double maxPrice) {
        this.maxPrice = maxPrice;
    }

    public Double getMinRating() {
        return minRating;
    }

    public void setMinRating(Double minRating) {
        this.minRating = minRating;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
