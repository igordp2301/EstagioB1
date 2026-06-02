package com.userscrud.crud_user.controller;

import com.userscrud.crud_user.dto.response.PerfilResponse;
import com.userscrud.crud_user.service.PerfilService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/perfis")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class PerfilController {

    private final PerfilService perfilService;

    @GetMapping
    @PreAuthorize("hasRole('GESTOR')")
    @Operation(summary = "Lista perfis disponiveis")
    public List<PerfilResponse> findPerfis() {
        return perfilService.findPerfis().stream().map(PerfilResponse::from).toList();
    }
}

