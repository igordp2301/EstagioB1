package com.userscrud.crud_user.controller;

import com.userscrud.crud_user.dto.request.AtribuirPerfilRequest;
import com.userscrud.crud_user.dto.request.UsuarioRequest;
import com.userscrud.crud_user.dto.response.UsuarioResponse;
import com.userscrud.crud_user.entity.Usuario;
import com.userscrud.crud_user.service.UsuarioService;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    @Operation(summary = "visualizarUsuarios")
    public List<UsuarioResponse> visualizarUsuarios(
            @RequestParam(required = false) Boolean ativo,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String perfil
    ) {
        return usuarioService.visualizarUsuarios(ativo, nome, email, perfil).stream().map(UsuarioResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "findUsuarios")
    public UsuarioResponse findUsuarios(@PathVariable UUID id) {
        return UsuarioResponse.from(usuarioService.findById(id));
    }

    @PostMapping
    @Operation(summary = "cadastrarUsuarios / createUsuarios")
    public ResponseEntity<UsuarioResponse> cadastrarUsuarios(@Valid @RequestBody UsuarioRequest request) {
        Usuario created = usuarioService.cadastrarUsuarios(request);
        return ResponseEntity.created(URI.create("/api/users/" + created.getId())).body(UsuarioResponse.from(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "atualizarUsuarios / updateUsuarios")
    public UsuarioResponse atualizarUsuarios(@PathVariable UUID id, @Valid @RequestBody UsuarioRequest request) {
        return UsuarioResponse.from(usuarioService.updateUsuarios(id, request));
    }

    @PatchMapping("/{id}/inativar")
    @Operation(summary = "inativarUsuario")
    public UsuarioResponse inativarUsuario(@PathVariable UUID id) {
        return UsuarioResponse.from(usuarioService.inativarUsuario(id));
    }

    @PatchMapping("/{id}/ativar")
    @Operation(summary = "ativarUsuario")
    public UsuarioResponse ativarUsuario(@PathVariable UUID id) {
        return UsuarioResponse.from(usuarioService.ativarUsuario(id));
    }

    @PatchMapping("/{id}/atribuir-perfil")
    @Operation(summary = "atribuirPerfil")
    public UsuarioResponse atribuirPerfil(@PathVariable UUID id, @Valid @RequestBody AtribuirPerfilRequest request) {
        return UsuarioResponse.from(usuarioService.atribuirPerfil(id, request.perfil()));
    }

    @PatchMapping("/{id}/remover-perfil")
    @Operation(summary = "removerPerfil")
    public UsuarioResponse removerPerfil(@PathVariable UUID id) {
        return UsuarioResponse.from(usuarioService.removerPerfil(id));
    }
}
