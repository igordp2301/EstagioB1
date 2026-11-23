package com.userscrud.crud_user.service;

import com.userscrud.crud_user.dto.request.RecursoRequest;
import com.userscrud.crud_user.entity.Recurso;
import com.userscrud.crud_user.exception.BusinessException;
import com.userscrud.crud_user.exception.ResourceNotFoundException;
import com.userscrud.crud_user.repository.AmbienteRepository;
import com.userscrud.crud_user.repository.RecursoRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RecursoService {

    private static final String NOME_DUPLICADO = "Já existe um recurso cadastrado com este nome.";

    private final RecursoRepository recursoRepository;
    private final AmbienteRepository ambienteRepository;

    @Transactional(readOnly = true)
    public List<Recurso> listarRecursos() {
        return recursoRepository.findAllByOrderByNomeAsc();
    }

    @Transactional
    public Recurso criarRecurso(RecursoRequest request) {
        String nome = request.nome().trim();
        validarNomeDisponivel(nome, null);

        Recurso recurso = Recurso.builder()
                .id(UUID.randomUUID())
                .nome(nome)
                .descricao(trimOrNull(request.descricao()))
                .build();
        return salvarRecurso(recurso);
    }

    @Transactional
    public Recurso atualizarRecurso(UUID id, RecursoRequest request) {
        Recurso recurso = findById(id);
        String nome = request.nome().trim();

        validarNomeDisponivel(nome, id);

        recurso.setNome(nome);
        recurso.setDescricao(trimOrNull(request.descricao()));
        return salvarRecurso(recurso);
    }

    @Transactional
    public void excluirRecurso(UUID id) {
        Recurso recurso = findById(id);
        boolean recursoEmUso = ambienteRepository.findAll().stream()
                .anyMatch(ambiente -> ambiente.getRecursos().stream().anyMatch(item -> item.getId().equals(id)));

        if (recursoEmUso) {
            throw new BusinessException("Recurso vinculado a ambiente não pode ser excluído.");
        }

        recursoRepository.delete(recurso);
    }

    @Transactional(readOnly = true)
    public Recurso findById(UUID id) {
        return recursoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recurso com id " + id + " não encontrado."));
    }

    @Transactional(readOnly = true)
    public Set<Recurso> findAllByIds(Set<UUID> ids) {
        Set<Recurso> recursos = new LinkedHashSet<>();
        if (ids == null || ids.isEmpty()) {
            return recursos;
        }
        ids.forEach(id -> recursos.add(findById(id)));
        return recursos;
    }

    private void validarNomeDisponivel(String nome, UUID idIgnorado) {
        if (recursoRepository.existeComNome(nome, idIgnorado)) {
            throw new BusinessException(NOME_DUPLICADO);
        }
    }

    private Recurso salvarRecurso(Recurso recurso) {
        try {
            return recursoRepository.saveAndFlush(recurso);
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException constraint
                    && ("uk_recurso_nome_ci".equals(constraint.getConstraintName())
                    || "recurso_nome_key".equals(constraint.getConstraintName()))) {
                throw new BusinessException(NOME_DUPLICADO);
            }
            throw exception;
        }
    }

    private String trimOrNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
