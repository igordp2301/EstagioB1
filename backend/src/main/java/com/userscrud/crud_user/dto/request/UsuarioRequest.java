package com.userscrud.crud_user.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record UsuarioRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Email @Pattern(regexp = "(?i)^[^@\\s]+@unifil\\.br$", message = "O e-mail deve pertencer ao dominio @unifil.br.") @Size(max = 160) String email,
        @Size(min = 6, max = 120) String senha,
        String perfil,
        @Size(max = 120) String territorioCampus,
        @Size(max = 120) String curso
) {
}
