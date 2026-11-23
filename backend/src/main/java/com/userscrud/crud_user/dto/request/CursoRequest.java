package com.userscrud.crud_user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CursoRequest(
        @NotBlank(message = "Nome do curso é obrigatório.")
        @Size(max = 120, message = "Nome do curso deve ter no máximo 120 caracteres.")
        String nome
) {}
