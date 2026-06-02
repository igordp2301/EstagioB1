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
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recursos")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('GESTOR')")
public class RecursoController {

    private final RecursoService recursoService;

    @GetMapping
    @Operation(summary = "Lista recursos cadastrados")
    public List<RecursoResponse> listarRecursos() {
        return recursoService.listarRecursos().stream().map(RecursoResponse::from).toList();
    }

    @PostMapping
    @Operation(summary = "Cria recurso para ambientes")
    public ResponseEntity<RecursoResponse> criarRecurso(@Valid @RequestBody RecursoRequest request) {
        Recurso created = recursoService.criarRecurso(request);
        return ResponseEntity.created(URI.create("/api/recursos/" + created.getId())).body(RecursoResponse.from(created));
    }
}

