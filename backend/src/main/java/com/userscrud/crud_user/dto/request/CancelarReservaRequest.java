package com.userscrud.crud_user.dto.request;

import jakarta.validation.constraints.Size;

public record CancelarReservaRequest(
        @Size(max = 500) String motivo
) {
}
