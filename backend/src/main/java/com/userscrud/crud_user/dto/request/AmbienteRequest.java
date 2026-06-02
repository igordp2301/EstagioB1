package com.userscrud.crud_user.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;
import java.util.UUID;

public record AmbienteRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Size(max = 80) String tipo,
        @NotNull @Min(1) Integer capacidade,
        @Size(max = 120) String territorioCampus,
        Set<UUID> recursoIds,
        @Size(max = 500) String observacoes
) {
}

