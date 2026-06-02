package com.userscrud.crud_user.exception;

import java.time.OffsetDateTime;
import java.util.List;

public record ApiErrorResponse(
        OffsetDateTime timestamp,
        int status,
        String title,
        String message,
        List<FieldValidationError> errors
) {
    public static ApiErrorResponse of(int status, String title, String message) {
        return new ApiErrorResponse(OffsetDateTime.now(), status, title, message, List.of());
    }
}

