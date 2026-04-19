package com.userscrud.crud_user.web;

import java.time.OffsetDateTime;
import java.util.List;

public record ValidationErrorResponse(
        OffsetDateTime timestamp,
        int status,
        String error,
        String message,
        List<FieldValidationError> fieldErrors
) {
}
