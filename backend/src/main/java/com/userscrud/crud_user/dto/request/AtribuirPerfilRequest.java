package com.userscrud.crud_user.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AtribuirPerfilRequest(@NotBlank String perfil) {
}

