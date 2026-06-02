package com.userscrud.crud_user.dto.response;

import com.userscrud.crud_user.entity.Reserva;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ReservaResponse(UUID id, UUID ambienteId, OffsetDateTime inicioEm, OffsetDateTime fimEm, String status) {
    public static ReservaResponse from(Reserva reserva) {
        return new ReservaResponse(
                reserva.getId(),
                reserva.getAmbiente() == null ? null : reserva.getAmbiente().getId(),
                reserva.getInicioEm(),
                reserva.getFimEm(),
                reserva.getStatus()
        );
    }
}

