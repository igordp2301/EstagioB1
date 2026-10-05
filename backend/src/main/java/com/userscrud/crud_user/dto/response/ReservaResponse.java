package com.userscrud.crud_user.dto.response;

import com.userscrud.crud_user.entity.Reserva;
import com.userscrud.crud_user.entity.ReservaStatus;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ReservaResponse(
        UUID id,
        UUID ambienteId,
        String ambienteNome,
        UUID solicitanteId,
        String solicitanteNome,
        UUID aprovadorId,
        String aprovadorNome,
        OffsetDateTime inicioEm,
        OffsetDateTime fimEm,
        Integer publicoPrevisto,
        String finalidade,
        ReservaStatus status,
        String motivoRejeicao,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm
) {
    public static ReservaResponse from(Reserva reserva) {
        return new ReservaResponse(
                reserva.getId(),
                reserva.getAmbiente() == null ? null : reserva.getAmbiente().getId(),
                reserva.getAmbiente() == null ? null : reserva.getAmbiente().getNome(),
                reserva.getSolicitante() == null ? null : reserva.getSolicitante().getId(),
                reserva.getSolicitante() == null ? null : reserva.getSolicitante().getNome(),
                reserva.getAprovador() == null ? null : reserva.getAprovador().getId(),
                reserva.getAprovador() == null ? null : reserva.getAprovador().getNome(),
                reserva.getInicioEm(),
                reserva.getFimEm(),
                reserva.getPublicoPrevisto(),
                reserva.getFinalidade(),
                reserva.getStatus(),
                reserva.getMotivoRejeicao(),
                reserva.getCriadoEm(),
                reserva.getAtualizadoEm()
        );
    }
}
