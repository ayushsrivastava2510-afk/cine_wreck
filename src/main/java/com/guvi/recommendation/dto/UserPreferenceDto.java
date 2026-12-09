package com.guvi.recommendation.dto;

import java.util.List;

public class UserPreferenceDto {
    private Long userId;
    private String preferredMediaType; // ALL, MOVIE, WEB_SERIES
    private List<String> preferredCategories; // Genres
    private List<String> preferredEras; // 2020s, 2010s, 2000s, 1990s
    private List<String> preferredCountries;
    private List<String> preferredLanguages;
    private String preferredDuration; // ANY, SHORT, MEDIUM, LONG
    private List<String> preferredTags;
    private Double maxPrice;
    private Double minRating;

    public UserPreferenceDto() {
    }

    public UserPreferenceDto(Long userId, String preferredMediaType, List<String> preferredCategories,
                             List<String> preferredEras, List<String> preferredCountries,
                             List<String> preferredLanguages, String preferredDuration,
                             Double minRating) {
        this.userId = userId;
        this.preferredMediaType = preferredMediaType;
        this.preferredCategories = preferredCategories;
        this.preferredEras = preferredEras;
        this.preferredCountries = preferredCountries;
        this.preferredLanguages = preferredLanguages;
        this.preferredDuration = preferredDuration;
        this.minRating = minRating;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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
}
