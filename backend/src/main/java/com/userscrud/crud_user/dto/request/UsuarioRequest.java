package com.userscrud.crud_user.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record UsuarioRequest(
        @NotBlank(message = "Nome é obrigatório.") @Size(max = 120, message = "Nome deve ter no máximo 120 caracteres.") String nome,
        @NotBlank(message = "E-mail é obrigatório.") @Email(message = "Informe um e-mail válido.") @Pattern(regexp = "(?i)^[^@\\s]+@unifil\\.br$", message = "O e-mail deve pertencer ao domínio @unifil.br.") @Size(max = 160, message = "E-mail deve ter no máximo 160 caracteres.") String email,
        @Size(min = 6, max = 120, message = "Senha deve ter entre 6 e 120 caracteres.") String senha,
        String perfil,
        @Size(max = 120, message = "Território/campus deve ter no máximo 120 caracteres.") String territorioCampus,
        @Size(max = 120, message = "Curso deve ter no máximo 120 caracteres.") String curso
) {
}
