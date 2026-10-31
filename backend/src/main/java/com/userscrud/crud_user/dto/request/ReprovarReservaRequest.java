package com.userscrud.crud_user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReprovarReservaRequest(
        @NotBlank(message = "Justificativa é obrigatória.") @Size(max = 500, message = "Justificativa deve ter no máximo 500 caracteres.") String justificativa
) {
}
