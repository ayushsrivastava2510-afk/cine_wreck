package com.guvi.recommendation.dto;

import java.util.List;

public class RecommendationResponseDto {
    private Long productId;
    private String title;
    private String mediaType;
    private String category;
    private List<String> genres;
    private String director;
    private List<String> cast;
    private Integer releaseYear;
    private String era;
    private String country;
    private String language;
    private String duration;
    private String description;
    private Double price;
    private Double rating;
    private String imageUrl;
    private Double matchScore;
    private String reason;
    private String algorithm;
    private Boolean inWatchlist = false;
    private Boolean isWatched = false;
    private String imdbId;
    private String imdbUrl;

    public RecommendationResponseDto() {
    }

    public RecommendationResponseDto(Long productId, String title, String mediaType, String category,
                                     List<String> genres, String director, List<String> cast,
                                     Integer releaseYear, String era, String country, String language,
                                     String duration, String description, Double price, Double rating,
                                     String imageUrl, Double matchScore, String reason, String algorithm,
                                     Boolean inWatchlist, Boolean isWatched) {
        this(productId, title, mediaType, category, genres, director, cast, releaseYear, era, country, language,
             duration, description, price, rating, imageUrl, matchScore, reason, algorithm, inWatchlist, isWatched, null, null);
    }

    public RecommendationResponseDto(Long productId, String title, String mediaType, String category,
                                     List<String> genres, String director, List<String> cast,
                                     Integer releaseYear, String era, String country, String language,
                                     String duration, String description, Double price, Double rating,
                                     String imageUrl, Double matchScore, String reason, String algorithm,
                                     Boolean inWatchlist, Boolean isWatched, String imdbId, String imdbUrl) {
        this.productId = productId;
        this.title = title;
        this.mediaType = mediaType;
        this.category = category;
        this.genres = genres;
        this.director = director;
        this.cast = cast;
        this.releaseYear = releaseYear;
        this.era = era;
        this.country = country;
        this.language = language;
        this.duration = duration;
        this.description = description;
        this.price = price;
        this.rating = rating;
        this.imageUrl = imageUrl;
        this.matchScore = matchScore;
        this.reason = reason;
        this.algorithm = algorithm;
        this.inWatchlist = inWatchlist != null ? inWatchlist : false;
        this.isWatched = isWatched != null ? isWatched : false;
        this.imdbId = imdbId;
        this.imdbUrl = imdbUrl;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMediaType() {
        return mediaType;
    }

    public void setMediaType(String mediaType) {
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

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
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

    public Double getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(Double matchScore) {
        this.matchScore = matchScore;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    public Boolean getInWatchlist() {
        return inWatchlist;
    }

    public void setInWatchlist(Boolean inWatchlist) {
        this.inWatchlist = inWatchlist;
    }

    public Boolean getIsWatched() {
        return isWatched;
    }

    public void setIsWatched(Boolean isWatched) {
        this.isWatched = isWatched;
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
