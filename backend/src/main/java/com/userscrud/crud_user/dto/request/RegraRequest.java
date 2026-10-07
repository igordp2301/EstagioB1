package com.userscrud.crud_user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RegraRequest(
        @NotBlank String tipo,
        @NotNull UUID ambienteId,
        @Size(max = 120) String curso,
        @Size(max = 500) String descricao,
        @NotNull OffsetDateTime inicioEm,
        @NotNull OffsetDateTime fimEm,
        Boolean ativo
) {
}
