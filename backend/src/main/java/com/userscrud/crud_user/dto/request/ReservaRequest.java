package com.userscrud.crud_user.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ReservaRequest(
        @NotNull(message = "Ambiente é obrigatório.") UUID ambienteId,
        @NotNull(message = "Data e horário de início são obrigatórios.") @Future(message = "Data e horário de início devem estar no futuro.") OffsetDateTime inicioEm,
        @NotNull(message = "Data e horário de término são obrigatórios.") @Future(message = "Data e horário de término devem estar no futuro.") OffsetDateTime fimEm,
        Integer publicoPrevisto,
        @NotBlank(message = "Finalidade é obrigatória.") @Size(max = 160, message = "Finalidade deve ter no máximo 160 caracteres.") String finalidade
) {
}
