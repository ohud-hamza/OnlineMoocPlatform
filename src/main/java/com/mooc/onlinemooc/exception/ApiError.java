package com.mooc.onlinemooc.exception;

import java.time.LocalDateTime;

/**
 * Error body returned by GlobalExceptionHandler.
 */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        String requestId) {
}
