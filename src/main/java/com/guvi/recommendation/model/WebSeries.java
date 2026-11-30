package com.guvi.recommendation.model;

import java.util.List;

/**
 * OOP Inheritance & Sealed Hierarchy:
 * WebSeries is a final implementation of sealed MediaItem.
 * Demonstrates Polymorphism by overriding abstract methods from MediaItem.
 */
public final class WebSeries extends MediaItem {

    private Integer seasonsCount;
    private Integer totalEpisodes;

    public WebSeries() {
        super();
        this.mediaType = MediaType.WEB_SERIES;
    }

    public WebSeries(Long id, String title, List<String> genres, String director, List<String> cast,
                     Integer releaseYear, String era, String country, String language, String duration,
                     String description, Double rating, String imageUrl, String imdbId, String imdbUrl,
                     Integer seasonsCount, Integer totalEpisodes) {
        super(id, title, MediaType.WEB_SERIES, (genres != null && !genres.isEmpty()) ? genres.get(0) : "Drama",
              genres, director, cast, releaseYear, era, country, language, duration, description, rating,
              imageUrl, imdbId, imdbUrl);
        this.seasonsCount = seasonsCount != null ? seasonsCount : 1;
        this.totalEpisodes = totalEpisodes != null ? totalEpisodes : 10;
    }

    public WebSeries(Long id, String title, String category, Double rating, Integer seasonsCount, Integer totalEpisodes) {
        this();
        this.id = id;
        this.title = title;
        this.category = category;
        this.rating = rating;
        this.seasonsCount = seasonsCount != null ? seasonsCount : 1;
        this.totalEpisodes = totalEpisodes != null ? totalEpisodes : 10;
    }

    @Override
    public String getMediaClassification() {
        return "Episodic Web Series (Streaming Television)";
    }

    @Override
    public double computeWeightMultiplier() {
        // Multi-season series have higher viewer engagement & bingeability multiplier
        if (seasonsCount != null && seasonsCount >= 3) {
            return 1.25; // High retention & binge multiplier
        }
        return 1.10;
    }

    @Override
    public String formatRuntimeSummary() {
        return seasonsCount + " Season" + (seasonsCount > 1 ? "s" : "") + " (" + totalEpisodes + " Episodes) [Series]";
    }

    public Integer getSeasonsCount() {
        return seasonsCount;
    }

    public void setSeasonsCount(Integer seasonsCount) {
        this.seasonsCount = seasonsCount;
    }

    public Integer getTotalEpisodes() {
        return totalEpisodes;
    }

    public void setTotalEpisodes(Integer totalEpisodes) {
        this.totalEpisodes = totalEpisodes;
    }
}
