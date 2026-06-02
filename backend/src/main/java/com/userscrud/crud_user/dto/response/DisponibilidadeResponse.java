package com.userscrud.crud_user.dto.response;

import java.util.UUID;

public record DisponibilidadeResponse(UUID ambienteId, boolean disponivel, String mensagem) {
}

