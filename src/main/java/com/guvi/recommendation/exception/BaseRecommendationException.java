package com.guvi.recommendation.exception;

import java.time.LocalDateTime;

/**
 * OOP Exception Handling: Abstract base class for custom application domain exceptions.
 */
public abstract class BaseRecommendationException extends RuntimeException {

    private final String errorCode;
    private final LocalDateTime timestamp;

    public BaseRecommendationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.timestamp = LocalDateTime.now();
    }

    public BaseRecommendationException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.timestamp = LocalDateTime.now();
    }

    public String getErrorCode() {
        return errorCode;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public abstract org.springframework.http.HttpStatus getHttpStatus();
}
