package com.userscrud.crud_user.controller;

import com.userscrud.crud_user.dto.request.CursoRequest;
import com.userscrud.crud_user.service.CursoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cursos")
@PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")
@RequiredArgsConstructor
public class CursoController {

    private final CursoService cursoService;

    @GetMapping
    public List<String> listarCursos() {
        return cursoService.listarNomes();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CursoResponse cadastrarCurso(@Valid @RequestBody CursoRequest request) {
        return new CursoResponse(cursoService.cadastrar(request.nome()));
    }

    public record CursoResponse(String nome) {}
}
