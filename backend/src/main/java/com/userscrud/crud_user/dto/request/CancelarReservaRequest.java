package com.userscrud.crud_user.dto.request;

import jakarta.validation.constraints.Size;

public record CancelarReservaRequest(
        @Size(max = 500, message = "Motivo deve ter no máximo 500 caracteres.") String motivo
) {
}
