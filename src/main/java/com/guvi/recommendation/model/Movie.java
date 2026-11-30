package com.guvi.recommendation.model;

import java.util.List;

/**
 * OOP Inheritance & Sealed Hierarchy:
 * Movie is a final implementation of sealed MediaItem.
 * Demonstrates Polymorphism by overriding abstract methods from MediaItem.
 */
public final class Movie extends MediaItem {

    private Integer durationMinutes;

    public Movie() {
        super();
        this.mediaType = MediaType.MOVIE;
    }

    public Movie(Long id, String title, List<String> genres, String director, List<String> cast,
                 Integer releaseYear, String era, String country, String language, String duration,
                 String description, Double rating, String imageUrl, String imdbId, String imdbUrl,
                 Integer durationMinutes) {
        super(id, title, MediaType.MOVIE, (genres != null && !genres.isEmpty()) ? genres.get(0) : "Drama",
              genres, director, cast, releaseYear, era, country, language, duration, description, rating,
              imageUrl, imdbId, imdbUrl);
        this.durationMinutes = durationMinutes != null ? durationMinutes : 120;
    }

    public Movie(Long id, String title, String category, Double rating, Integer durationMinutes, String director) {
        this();
        this.id = id;
        this.title = title;
        this.category = category;
        this.rating = rating;
        this.durationMinutes = durationMinutes != null ? durationMinutes : 120;
        this.director = director;
    }

    @Override
    public String getMediaClassification() {
        return "Feature Film (Theatrical Cinema)";
    }

    @Override
    public double computeWeightMultiplier() {
        // Feature films have standard cinematic scale factor
        if (durationMinutes != null && durationMinutes > 150) {
            return 1.15; // Epic runtime bonus
        }
        return 1.0;
    }

    @Override
    public String formatRuntimeSummary() {
        return (durationMinutes != null ? durationMinutes : 120) + " mins [Theatrical Movie]";
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
