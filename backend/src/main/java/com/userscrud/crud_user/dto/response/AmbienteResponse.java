package com.userscrud.crud_user.dto.response;

import com.userscrud.crud_user.entity.Ambiente;
import com.userscrud.crud_user.entity.AmbienteEstado;
import java.util.UUID;
import java.util.List;

public record AmbienteResponse(
        UUID id,
        String nome,
        String tipo,
        Integer capacidade,
        String territorioCampus,
        List<RecursoResponse> recursos,
        boolean ativo,
        String observacoes,
        AmbienteEstado estado
) {
    public static AmbienteResponse from(Ambiente ambiente) {
        return new AmbienteResponse(
                ambiente.getId(),
                ambiente.getNome(),
                ambiente.getTipo(),
                ambiente.getCapacidade(),
                ambiente.getTerritorioCampus(),
                ambiente.getRecursos().stream().map(RecursoResponse::from).toList(),
                ambiente.isAtivo(),
                ambiente.getObservacoes(),
                ambiente.getEstado()
        );
    }
}
