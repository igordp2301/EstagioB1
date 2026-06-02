package com.userscrud.crud_user.dto.response;

import com.userscrud.crud_user.entity.Recurso;
import java.util.UUID;

public record RecursoResponse(UUID id, String nome, String descricao) {
    public static RecursoResponse from(Recurso recurso) {
        return new RecursoResponse(recurso.getId(), recurso.getNome(), recurso.getDescricao());
    }
}

