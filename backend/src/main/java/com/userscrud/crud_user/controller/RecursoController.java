package com.userscrud.crud_user.controller;

import com.userscrud.crud_user.dto.request.RecursoRequest;
import com.userscrud.crud_user.dto.response.RecursoResponse;
import com.userscrud.crud_user.entity.Recurso;
import com.userscrud.crud_user.service.RecursoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recursos")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")
public class RecursoController {

    private final RecursoService recursoService;

    @GetMapping
    @Operation(summary = "Lista recursos cadastrados")
    public List<RecursoResponse> listarRecursos() {
        return recursoService.listarRecursos().stream().map(RecursoResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca recurso por id")
    public RecursoResponse buscarRecurso(@PathVariable UUID id) {
        return RecursoResponse.from(recursoService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria recurso para ambientes")
    public ResponseEntity<RecursoResponse> criarRecurso(@Valid @RequestBody RecursoRequest request) {
        Recurso created = recursoService.criarRecurso(request);
        return ResponseEntity.created(URI.create("/api/recursos/" + created.getId())).body(RecursoResponse.from(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza recurso")
    public RecursoResponse atualizarRecurso(@PathVariable UUID id, @Valid @RequestBody RecursoRequest request) {
        return RecursoResponse.from(recursoService.atualizarRecurso(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui recurso")
    public ResponseEntity<Void> excluirRecurso(@PathVariable UUID id) {
        recursoService.excluirRecurso(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
