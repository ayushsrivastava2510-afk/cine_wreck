package com.guvi.recommendation.exception;

/**
 * Thrown when a movie or web series is not found by ID or IMDb ID.
 */
public class MediaNotFoundException extends BaseRecommendationException {

    public MediaNotFoundException(Long id) {
        super("Media item with ID " + id + " was not found in catalog.", "MEDIA_NOT_FOUND");
    }

    public MediaNotFoundException(String identifier) {
        super("Media item '" + identifier + "' was not found in catalog.", "MEDIA_NOT_FOUND");
    }

    @Override
    public org.springframework.http.HttpStatus getHttpStatus() {
        return org.springframework.http.HttpStatus.NOT_FOUND;
    }
}
