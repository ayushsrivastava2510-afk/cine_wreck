package com.guvi.recommendation.dto;

import java.time.LocalDateTime;

/**
 * Standardized API Error Response DTO for exception handling.
 */
public class ErrorResponseDto {

    private boolean success;
    private String errorCode;
    private String errorMessage;
    private int status;
    private LocalDateTime timestamp;

    public ErrorResponseDto() {
    }

    public ErrorResponseDto(String errorCode, String errorMessage, int status) {
        this.success = false;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.status = status;
        this.timestamp = LocalDateTime.now();
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
