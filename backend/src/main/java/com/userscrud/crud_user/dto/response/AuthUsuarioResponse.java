package com.userscrud.crud_user.dto.response;

import com.userscrud.crud_user.entity.Usuario;
import java.util.UUID;

public record AuthUsuarioResponse(UUID id, String nome, String email, String perfil, String territorioCampus, String curso, boolean ativo) {
    public static AuthUsuarioResponse from(Usuario usuario) {
        return new AuthUsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil() == null ? null : usuario.getPerfil().name(),
                usuario.getTerritorioCampus(),
                usuario.getCurso(),
                usuario.isAtivo()
        );
    }
}
