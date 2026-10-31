package com.userscrud.crud_user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RegraRequest(
        @NotBlank(message = "Tipo é obrigatório.") String tipo,
        @NotNull(message = "Ambiente é obrigatório.") UUID ambienteId,
        @Size(max = 120, message = "Curso deve ter no máximo 120 caracteres.") String curso,
        @Size(max = 500, message = "Descrição deve ter no máximo 500 caracteres.") String descricao,
        @NotNull(message = "Início da vigência é obrigatório.") OffsetDateTime inicioEm,
        @NotNull(message = "Fim da vigência é obrigatório.") OffsetDateTime fimEm,
        Boolean ativo
) {
}
