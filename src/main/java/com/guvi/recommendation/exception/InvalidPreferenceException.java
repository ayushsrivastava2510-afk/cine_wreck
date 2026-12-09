package com.guvi.recommendation.exception;

/**
 * Thrown when submitted user preference values are invalid.
 */
public class InvalidPreferenceException extends BaseRecommendationException {

    public InvalidPreferenceException(String message) {
        super(message, "INVALID_PREFERENCE");
    }

    @Override
    public org.springframework.http.HttpStatus getHttpStatus() {
        return org.springframework.http.HttpStatus.BAD_REQUEST;
    }
}
