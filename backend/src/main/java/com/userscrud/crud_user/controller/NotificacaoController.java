package com.userscrud.crud_user.controller;

import com.userscrud.crud_user.dto.response.NotificacaoResponse;
import com.userscrud.crud_user.service.NotificacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notificacoes")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'GESTOR', 'PROFESSOR')")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    @GetMapping
    @Operation(summary = "listarNotificacoesNaoLidas")
    public List<NotificacaoResponse> listarNaoLidas() {
        return notificacaoService.listarNaoLidas().stream().map(NotificacaoResponse::from).toList();
    }

    @PatchMapping("/marcar-como-lidas")
    @Operation(summary = "marcarNotificacoesComoLidas")
    public void marcarComoLidas() {
        notificacaoService.marcarComoLidas();
    }
}
