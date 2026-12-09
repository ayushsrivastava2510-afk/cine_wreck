package com.guvi.recommendation.exception;

/**
 * Thrown when low-level JDBC SQL or database operations fail.
 */
public class DatabaseOperationException extends BaseRecommendationException {

    public DatabaseOperationException(String message, Throwable cause) {
        super(message, "DATABASE_OPERATION_ERROR", cause);
    }

    public DatabaseOperationException(String message) {
        super(message, "DATABASE_OPERATION_ERROR");
    }

    @Override
    public org.springframework.http.HttpStatus getHttpStatus() {
        return org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
