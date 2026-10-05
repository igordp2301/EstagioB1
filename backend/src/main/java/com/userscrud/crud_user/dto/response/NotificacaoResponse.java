package com.userscrud.crud_user.dto.response;

import com.userscrud.crud_user.entity.Notificacao;
import java.time.OffsetDateTime;
import java.util.UUID;

public record NotificacaoResponse(
        UUID id,
        String tipo,
        String evento,
        String titulo,
        String mensagem,
        String status,
        OffsetDateTime criadaEm
) {
    public static NotificacaoResponse from(Notificacao notificacao) {
        return new NotificacaoResponse(
                notificacao.getId(),
                notificacao.getTipo(),
                notificacao.getEvento(),
                notificacao.getTitulo(),
                notificacao.getMensagem(),
                notificacao.getStatus(),
                notificacao.getCriadaEm()
        );
    }
}