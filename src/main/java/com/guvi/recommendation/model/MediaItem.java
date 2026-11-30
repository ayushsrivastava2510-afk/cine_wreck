package com.guvi.recommendation.model;

import java.util.ArrayList;
import java.util.List;

/**
 * OOP Core: Sealed Abstract Base Class demonstrating Inheritance, Abstraction, Polymorphism,
 * and Java 17/21 Sealed Class Hierarchy with Pattern Matching support.
 * Subclasses: Movie and WebSeries are the only permitted implementations.
 */
public abstract sealed class MediaItem permits Movie, WebSeries {

    protected Long id;
    protected String title;
    protected MediaType mediaType;
    protected String category;
    protected List<String> genres = new ArrayList<>();
    protected String director;
    protected List<String> cast = new ArrayList<>();
    protected Integer releaseYear;
    protected String era;
    protected String country;
    protected String language;
    protected String duration;
    protected String description;
    protected Double rating;
    protected String imageUrl;
    protected String imdbId;
    protected String imdbUrl;

    public MediaItem() {
    }

    public MediaItem(Long id, String title, MediaType mediaType, String category, List<String> genres,
                     String director, List<String> cast, Integer releaseYear, String era, String country,
                     String language, String duration, String description, Double rating, String imageUrl,
                     String imdbId, String imdbUrl) {
        this.id = id;
        this.title = title;
        this.mediaType = mediaType;
        this.category = category;
        this.genres = genres != null ? genres : new ArrayList<>();
        this.director = director;
        this.cast = cast != null ? cast : new ArrayList<>();
        this.releaseYear = releaseYear;
        this.era = era;
        this.country = country;
        this.language = language;
        this.duration = duration;
        this.description = description;
        this.rating = rating;
        this.imageUrl = imageUrl;
        this.imdbId = imdbId;
        this.imdbUrl = imdbUrl;
    }

    // ==========================================
    // POLYMORPHIC ABSTRACT METHODS
    // ==========================================

    /**
     * Polymorphic method to get media classification description.
     */
    public abstract String getMediaClassification();

    /**
     * Polymorphic algorithm weight multiplier based on media format.
     */
    public abstract double computeWeightMultiplier();

    /**
     * Polymorphic runtime formatting.
     */
    public abstract String formatRuntimeSummary();

    // ==========================================
    // MODERN JAVA PATTERN MATCHING WITH SEALED TYPES
    // ==========================================

    /**
     * Pattern matching switch expression over sealed hierarchy (Java 17/21).
     * No default clause required due to compiler-enforced exhaustiveness.
     */
    public static String describeMediaItemPattern(MediaItem item) {
        if (item == null) {
            return "Unknown Media (null)";
        }
        return switch (item) {
            case Movie m -> "Feature Film: " + m.getTitle() + " (" + m.formatRuntimeSummary() + ") directed by " + m.getDirector();
            case WebSeries s -> "Series: " + s.getTitle() + " (" + s.getSeasonsCount() + " seasons, " + s.getTotalEpisodes() + " episodes)";
        };
    }

    // ==========================================
    // CONCRETE LOGIC (Code reuse through Inheritance)
    // ==========================================

    public boolean isMasterpiece() {
        return this.rating != null && this.rating >= 8.5;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public MediaType getMediaType() {
        return mediaType;
    }

    public void setMediaType(MediaType mediaType) {
        this.mediaType = mediaType;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<String> getGenres() {
        return genres;
    }

    public void setGenres(List<String> genres) {
        this.genres = genres;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public List<String> getCast() {
        return cast;
    }

    public void setCast(List<String> cast) {
        this.cast = cast;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public String getEra() {
        return era;
    }

    public void setEra(String era) {
        this.era = era;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getImdbId() {
        return imdbId;
    }

    public void setImdbId(String imdbId) {
        this.imdbId = imdbId;
    }

    public String getImdbUrl() {
        return imdbUrl;
    }

    public void setImdbUrl(String imdbUrl) {
        this.imdbUrl = imdbUrl;
    }
}
