package com.userscrud.crud_user.dto.response;

import com.userscrud.crud_user.entity.Usuario;
import com.userscrud.crud_user.entity.UsuarioEstado;
import java.time.OffsetDateTime;
import java.util.UUID;

public record UsuarioResponse(
        UUID id,
        String nome,
        String email,
        boolean ativo,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm,
        PerfilResponse perfil,
        UsuarioEstado estado
) {
    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.isAtivo(),
                usuario.getCriadoEm(),
                usuario.getAtualizadoEm(),
                PerfilResponse.from(usuario.getPerfil()),
                usuario.getEstado()
        );
    }
}

