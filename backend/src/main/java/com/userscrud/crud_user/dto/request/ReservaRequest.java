package com.userscrud.crud_user.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ReservaRequest(
        @NotNull UUID ambienteId,
        @NotNull @Future OffsetDateTime inicioEm,
        @NotNull @Future OffsetDateTime fimEm,
        Integer publicoPrevisto,
        @NotBlank @Size(max = 160) String finalidade
) {
}
