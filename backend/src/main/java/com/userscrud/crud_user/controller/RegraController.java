package com.userscrud.crud_user.controller;

import com.userscrud.crud_user.dto.request.RegraRequest;
import com.userscrud.crud_user.dto.response.RegraResponse;
import com.userscrud.crud_user.entity.Regra;
import com.userscrud.crud_user.service.RegraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/regras")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")
public class RegraController {

    private final RegraService regraService;

    @GetMapping
    @Operation(summary = "listarRegras")
    public List<RegraResponse> listarRegras(
            @RequestParam(required = false) Boolean ativo,
            @RequestParam(required = false) UUID ambienteId,
            @RequestParam(required = false) String tipo
    ) {
        return regraService.listarRegras(ativo, ambienteId, tipo).stream().map(RegraResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "visualizarRegra")
    public RegraResponse visualizarRegra(@PathVariable UUID id) {
        return RegraResponse.from(regraService.visualizarRegra(id));
    }

    @PostMapping
    @Operation(summary = "criarRegra")
    public ResponseEntity<RegraResponse> criarRegra(@Valid @RequestBody RegraRequest request) {
        Regra created = regraService.criarRegra(request);
        return ResponseEntity.created(URI.create("/api/regras/" + created.getId())).body(RegraResponse.from(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "atualizarRegra")
    public RegraResponse atualizarRegra(@PathVariable UUID id, @Valid @RequestBody RegraRequest request) {
        return RegraResponse.from(regraService.atualizarRegra(id, request));
    }

    @PatchMapping("/{id}/inativar")
    @Operation(summary = "inativarRegra")
    public RegraResponse inativarRegra(@PathVariable UUID id) {
        return RegraResponse.from(regraService.inativarRegra(id));
    }

    @PatchMapping("/{id}/ativar")
    @Operation(summary = "ativarRegra")
    public RegraResponse ativarRegra(@PathVariable UUID id) {
        return RegraResponse.from(regraService.ativarRegra(id));
    }
}
