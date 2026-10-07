package com.userscrud.crud_user.controller;

import com.userscrud.crud_user.dto.request.AmbienteRequest;
import com.userscrud.crud_user.dto.response.AmbienteResponse;
import com.userscrud.crud_user.dto.response.DisponibilidadeResponse;
import com.userscrud.crud_user.dto.response.ReservaResponse;
import com.userscrud.crud_user.entity.Ambiente;
import com.userscrud.crud_user.service.AmbienteService;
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
@RequestMapping("/api/ambientes")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'GESTOR', 'PROFESSOR')")
public class AmbienteController {

    private final AmbienteService ambienteService;

    @GetMapping
    @Operation(summary = "visualizarAmbientes")
    public List<AmbienteResponse> visualizarAmbientes(
            @RequestParam(required = false) Boolean ativo,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String campus,
            @RequestParam(required = false) UUID recursoId
    ) {
        return ambienteService.visualizarAmbientes(ativo, nome, tipo, campus, recursoId).stream().map(AmbienteResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "findAmbientes")
    public AmbienteResponse findAmbientes(@PathVariable UUID id) {
        return AmbienteResponse.from(ambienteService.findById(id));
    }

    @PostMapping
    @Operation(summary = "cadastrarAmbientes / createAmbientes")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")
    public ResponseEntity<AmbienteResponse> cadastrarAmbientes(@Valid @RequestBody AmbienteRequest request) {
        Ambiente created = ambienteService.cadastrarAmbientes(request);
        return ResponseEntity.created(URI.create("/api/ambientes/" + created.getId())).body(AmbienteResponse.from(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "atualizarAmbientes / updateAmbientes")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")
    public AmbienteResponse atualizarAmbientes(@PathVariable UUID id, @Valid @RequestBody AmbienteRequest request) {
        return AmbienteResponse.from(ambienteService.updateAmbientes(id, request));
    }

    @PatchMapping("/{id}/inativar")
    @Operation(summary = "inativarAmbientes")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")
    public AmbienteResponse inativarAmbientes(@PathVariable UUID id) {
        return AmbienteResponse.from(ambienteService.inativarAmbientes(id));
    }

    @PatchMapping("/{id}/ativar")
    @Operation(summary = "ativarAmbientes")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")
    public AmbienteResponse ativarAmbientes(@PathVariable UUID id) {
        return AmbienteResponse.from(ambienteService.ativarAmbientes(id));
    }

    @GetMapping("/{id}/disponibilidade")
    @Operation(summary = "verificarDisponibilidade")
    public DisponibilidadeResponse verificarDisponibilidade(@PathVariable UUID id) {
        return ambienteService.verificarDisponibilidade(id);
    }

    @GetMapping("/{id}/reservas")
    @Operation(summary = "listarReservas")
    public List<ReservaResponse> listarReservas(@PathVariable UUID id) {
        return ambienteService.listarReservas(id).stream().map(ReservaResponse::from).toList();
    }
}
