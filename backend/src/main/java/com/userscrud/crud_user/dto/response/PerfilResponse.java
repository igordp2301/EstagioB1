package com.userscrud.crud_user.dto.response;

import com.userscrud.crud_user.entity.Perfil;
import java.util.UUID;

public record PerfilResponse(UUID id, String nome, String descricao) {
    public static PerfilResponse from(Perfil perfil) {
        if (perfil == null) {
            return null;
        }
        return new PerfilResponse(perfil.getId(), perfil.getNome(), perfil.getDescricao());
    }
}

