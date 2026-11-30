package com.guvi.recommendation.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "media_items")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MediaType mediaType = MediaType.MOVIE;

    @Column(nullable = false)
    private String category; // Primary genre / category

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "media_genres", joinColumns = @JoinColumn(name = "media_id"))
    @Column(name = "genre")
    private List<String> genres = new ArrayList<>();

    private String director;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "media_cast", joinColumns = @JoinColumn(name = "media_id"))
    @Column(name = "actor")
    private List<String> cast = new ArrayList<>();

    private Integer releaseYear = 2020;

    private String era = "2020s"; // 2020s, 2010s, 2000s, 1990s, Classic

    private String country = "USA";

    private String language = "English";

    private String duration = "120 mins"; // e.g. "148 mins" or "4 Seasons"

    @Column(length = 3000)
    private String description; // Synopsis

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "media_tags", joinColumns = @JoinColumn(name = "media_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    private Double price = 0.0;

    private Double rating = 8.5; // IMDb / Community rating (1.0 to 10.0)

    private Integer ratingCount = 100;

    private String imageUrl; // Poster URL

    private Integer clickCount = 0;

    private Integer watchlistCount = 0;

    private Integer purchaseCount = 0;

    private String imdbId; // e.g. tt1375666

    private String imdbUrl; // e.g. https://www.imdb.com/title/tt1375666/

    public Product() {
    }

    public Product(String title, MediaType mediaType, List<String> genres, String director,
                   List<String> cast, Integer releaseYear, String era, String country,
                   String language, String duration, String description, Double rating, String posterUrl) {
        this(title, mediaType, genres, director, cast, releaseYear, era, country, language, duration, description, rating, posterUrl, null);
    }

    public Product(String title, MediaType mediaType, List<String> genres, String director,
                   List<String> cast, Integer releaseYear, String era, String country,
                   String language, String duration, String description, Double rating, String posterUrl, String imdbId) {
        this.title = title;
        this.mediaType = mediaType;
        this.category = (genres != null && !genres.isEmpty()) ? genres.get(0) : "Drama";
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
        this.imageUrl = posterUrl;
        this.imdbId = imdbId;
        this.imdbUrl = imdbId != null ? "https://www.imdb.com/title/" + imdbId + "/" : null;
        this.tags = new ArrayList<>();
        if (genres != null) this.tags.addAll(genres);
        if (era != null) this.tags.add(era);
        if (country != null) this.tags.add(country);
        if (language != null) this.tags.add(language);
        this.clickCount = 0;
        this.watchlistCount = 0;
        this.purchaseCount = 0;
        this.ratingCount = 50;
    }

    public Product(String title, String mediaTypeStr, String category, Double rating, Integer releaseYear,
                   String country, String language, Integer durationMins, String imdbId, String imageUrl,
                   String description, String director, String actor) {
        this();
        this.title = title;
        this.mediaType = ("SERIES".equalsIgnoreCase(mediaTypeStr) || "WEB_SERIES".equalsIgnoreCase(mediaTypeStr)) ? MediaType.WEB_SERIES : MediaType.MOVIE;
        this.category = category;
        if (category != null) this.genres.add(category);
        this.rating = rating;
        this.releaseYear = releaseYear;
        this.country = country;
        this.language = language;
        this.duration = durationMins != null ? durationMins + " mins" : "120 mins";
        this.imdbId = imdbId;
        this.imageUrl = imageUrl;
        this.description = description;
        this.director = director;
        if (actor != null) this.cast.add(actor);
    }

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

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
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

    public Integer getRatingCount() {
        return ratingCount;
    }

    public void setRatingCount(Integer ratingCount) {
        this.ratingCount = ratingCount;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Integer getClickCount() {
        return clickCount;
    }

    public void setClickCount(Integer clickCount) {
        this.clickCount = clickCount;
    }

    public Integer getWatchlistCount() {
        return watchlistCount;
    }

    public void setWatchlistCount(Integer watchlistCount) {
        this.watchlistCount = watchlistCount;
    }

    public Integer getPurchaseCount() {
        return purchaseCount;
    }

    public void setPurchaseCount(Integer purchaseCount) {
        this.purchaseCount = purchaseCount;
    }

    public String getImdbId() {
        return imdbId;
    }

    public void setImdbId(String imdbId) {
        this.imdbId = imdbId;
        if (imdbId != null && this.imdbUrl == null) {
            this.imdbUrl = "https://www.imdb.com/title/" + imdbId + "/";
        }
    }

    public String getImdbUrl() {
        return imdbUrl;
    }

    public void setImdbUrl(String imdbUrl) {
        this.imdbUrl = imdbUrl;
    }

    /**
     * Converts JPA Product entity to polymorphic OOP MediaItem hierarchy (Movie / WebSeries).
     */
    public MediaItem toMediaItem() {
        if (this.mediaType == MediaType.WEB_SERIES) {
            int seasons = 1;
            if (this.duration != null && this.duration.contains("Season")) {
                try {
                    seasons = Integer.parseInt(this.duration.split(" ")[0].trim());
                } catch (Exception ignored) { }
            }
            return new WebSeries(id, title, genres, director, cast, releaseYear, era, country, language,
                    duration, description, rating, imageUrl, imdbId, imdbUrl, seasons, seasons * 8);
        } else {
            int mins = 120;
            if (this.duration != null && this.duration.contains("min")) {
                try {
                    mins = Integer.parseInt(this.duration.split(" ")[0].trim());
                } catch (Exception ignored) { }
            }
            return new Movie(id, title, genres, director, cast, releaseYear, era, country, language,
                    duration, description, rating, imageUrl, imdbId, imdbUrl, mins);
        }
    }
}

