package com.userscrud.crud_user.dto.response;

import com.userscrud.crud_user.entity.Regra;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RegraResponse(
        UUID id,
        String tipo,
        UUID ambienteId,
        String ambienteNome,
        String territorioCampus,
        String curso,
        String descricao,
        OffsetDateTime inicioEm,
        OffsetDateTime fimEm,
        Boolean ativo
) {
    public static RegraResponse from(Regra regra) {
        return new RegraResponse(
                regra.getId(),
                regra.getTipo().name(),
                regra.getAmbiente().getId(),
                regra.getAmbiente().getNome(),
                regra.getAmbiente().getTerritorioCampus(),
                regra.getCurso(),
                regra.getDescricao(),
                regra.getInicioEm(),
                regra.getFimEm(),
                regra.getAtivo()
        );
    }
}
