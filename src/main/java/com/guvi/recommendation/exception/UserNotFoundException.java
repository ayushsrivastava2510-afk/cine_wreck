package com.guvi.recommendation.exception;

/**
 * Thrown when a user account or persona is not found.
 */
public class UserNotFoundException extends BaseRecommendationException {

    public UserNotFoundException(Long userId) {
        super("User with ID " + userId + " was not found.", "USER_NOT_FOUND");
    }

    @Override
    public org.springframework.http.HttpStatus getHttpStatus() {
        return org.springframework.http.HttpStatus.NOT_FOUND;
    }
}
