package com.userscrud.crud_user.service;

import com.userscrud.crud_user.dto.request.UsuarioRequest;
import com.userscrud.crud_user.entity.UsuarioPerfil;
import com.userscrud.crud_user.entity.Usuario;
import com.userscrud.crud_user.exception.BusinessException;
import com.userscrud.crud_user.exception.ResourceNotFoundException;
import com.userscrud.crud_user.repository.UsuarioRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<Usuario> visualizarUsuarios() {
        return findUsuarios(true, null, null, null);
    }

    @Transactional(readOnly = true)
    public List<Usuario> visualizarUsuarios(Boolean ativo, String nome, String email, String perfil) {
        return findUsuarios(ativo, nome, email, perfil);
    }

    @Transactional
    public Usuario cadastrarUsuarios(UsuarioRequest request) {
        return createUsuarios(enviarDadosUsuarios(request));
    }

    public UsuarioRequest enviarDadosUsuarios(UsuarioRequest request) {
        return request;
    }

    @Transactional(readOnly = true)
    public Usuario validarCredenciais(String email) {
        Usuario usuario = findByEmail(email);
        if (!usuario.isAtivo()) {
            throw new BusinessException("Usuario inativo nao pode autenticar.");
        }
        return usuario;
    }

    @Transactional
    public Usuario createUsuarios(UsuarioRequest request) {
        validarAlteracoes(request, null, true);
        UsuarioPerfil perfil = parsePerfil(request.perfil());
        Usuario usuario = Usuario.builder()
                .nome(request.nome().trim())
                .email(normalizeEmail(request.email()))
                .senhaHash(passwordEncoder.encode(request.senha().trim()))
                .perfil(perfil)
                .territorioCampus(trimOrNull(request.territorioCampus()))
                .curso(trimOrNull(request.curso()))
                .build();
        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public List<Usuario> findUsuarios() {
        return usuarioRepository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public List<Usuario> findUsuarios(Boolean ativo, String nome, String email, String perfil) {
        Specification<Usuario> spec = Specification.where(null);

        if (ativo != null) {
            spec = spec.and((root, query, builder) -> builder.equal(root.get("ativo"), ativo));
        }

        if (StringUtils.hasText(nome)) {
            String termo = "%" + nome.trim().toLowerCase() + "%";
            spec = spec.and((root, query, builder) -> builder.like(builder.lower(root.get("nome")), termo));
        }

        if (StringUtils.hasText(email)) {
            String termo = "%" + email.trim().toLowerCase() + "%";
            spec = spec.and((root, query, builder) -> builder.like(builder.lower(root.get("email")), termo));
        }

        if (StringUtils.hasText(perfil)) {
            String perfilNormalizado = perfil.trim().toUpperCase();
            spec = spec.and((root, query, builder) -> builder.equal(root.get("perfil"), UsuarioPerfil.valueOf(perfilNormalizado)));
        }

        return usuarioRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "nome"));
    }

    @Transactional(readOnly = true)
    public Usuario findById(UUID id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario com id " + id + " nao encontrado."));
    }

    @Transactional(readOnly = true)
    public Usuario findByEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("Usuario com e-mail " + email + " nao encontrado."));
    }

    @Transactional
    public Usuario updateUsuarios(UUID id, UsuarioRequest request) {
        return atualizarUsuarios(id, request);
    }

    @Transactional
    public Usuario atualizarUsuarios(UUID id, UsuarioRequest request) {
        Usuario usuario = findById(id);
        validarAlteracoes(request, id, false);
        usuario.setNome(request.nome().trim());
        usuario.setEmail(normalizeEmail(request.email()));
        usuario.setPerfil(parsePerfil(request.perfil()));
        usuario.setTerritorioCampus(trimOrNull(request.territorioCampus()));
        usuario.setCurso(trimOrNull(request.curso()));
        if (StringUtils.hasText(request.senha())) {
            usuario.setSenhaHash(passwordEncoder.encode(request.senha().trim()));
        }
        return usuarioRepository.save(usuario);
    }

    public void validarAlteracoes(UsuarioRequest request, UUID currentId, boolean passwordRequired) {
        if (passwordRequired && !StringUtils.hasText(request.senha())) {
            throw new BusinessException("Senha e obrigatoria para cadastrar usuario.");
        }
        UsuarioPerfil perfil = parsePerfil(request.perfil());
        if (perfil == UsuarioPerfil.GESTOR && !StringUtils.hasText(request.territorioCampus())) {
            throw new BusinessException("Territorio/campus e obrigatorio para gestores.");
        }
        if (perfil == UsuarioPerfil.PROFESSOR && !StringUtils.hasText(request.curso())) {
            throw new BusinessException("Curso e obrigatorio para professores.");
        }
        usuarioRepository.findByEmailIgnoreCase(normalizeEmail(request.email()))
                .filter(usuario -> !usuario.getId().equals(currentId))
                .ifPresent(usuario -> exibirErros("Já existe um usuario cadastrado com este e-mail."));
    }

    public void exibirErros(String message) {
        throw new BusinessException(message);
    }

    @Transactional
    public Usuario inativarUsuario(UUID id) {
        Usuario usuario = findById(id);
        usuario.setAtivo(false);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario ativarUsuario(UUID id) {
        Usuario usuario = findById(id);
        usuario.setAtivo(true);
        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Usuario autenticarUsuarios(String email) {
        return validarCredenciais(email);
    }

    @Transactional
    public Usuario atribuirPerfil(UUID id, String perfil) {
        Usuario usuario = findById(id);
        usuario.setPerfil(parsePerfil(perfil));
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario removerPerfil(UUID id) {
        Usuario usuario = findById(id);
        usuario.setPerfil(null);
        return usuarioRepository.save(usuario);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private UsuarioPerfil parsePerfil(String perfil) {
        if (!StringUtils.hasText(perfil)) {
            return null;
        }
        try {
            return UsuarioPerfil.valueOf(perfil.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("Perfil deve ser ADMIN, GESTOR ou PROFESSOR.");
        }
    }

    private String trimOrNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
