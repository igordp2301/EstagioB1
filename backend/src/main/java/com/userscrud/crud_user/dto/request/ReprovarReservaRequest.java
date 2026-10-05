package com.userscrud.crud_user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReprovarReservaRequest(
        @NotBlank @Size(max = 500) String justificativa
) {
}
