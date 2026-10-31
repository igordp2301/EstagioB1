package com.userscrud.crud_user.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;
import java.util.UUID;

public record AmbienteRequest(
        @NotBlank(message = "Nome é obrigatório.") @Size(max = 120, message = "Nome deve ter no máximo 120 caracteres.") String nome,
        @NotBlank(message = "Tipo é obrigatório.") @Size(max = 80, message = "Tipo deve ter no máximo 80 caracteres.") String tipo,
        @NotNull(message = "Capacidade é obrigatória.") @Min(value = 1, message = "Capacidade deve ser maior que zero.") Integer capacidade,
        @Size(max = 120, message = "Território/campus deve ter no máximo 120 caracteres.") String territorioCampus,
        Set<UUID> recursoIds,
        @Size(max = 500, message = "Observações devem ter no máximo 500 caracteres.") String observacoes
) {
}

