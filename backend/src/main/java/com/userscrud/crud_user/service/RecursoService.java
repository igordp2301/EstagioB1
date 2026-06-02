package com.userscrud.crud_user.service;

import com.userscrud.crud_user.dto.request.RecursoRequest;
import com.userscrud.crud_user.entity.Recurso;
import com.userscrud.crud_user.exception.BusinessException;
import com.userscrud.crud_user.exception.ResourceNotFoundException;
import com.userscrud.crud_user.repository.RecursoRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RecursoService {

    private final RecursoRepository recursoRepository;

    @Transactional(readOnly = true)
    public List<Recurso> listarRecursos() {
        return recursoRepository.findAllByOrderByNomeAsc();
    }

    @Transactional
    public Recurso criarRecurso(RecursoRequest request) {
        String nome = request.nome().trim();
        recursoRepository.findByNomeIgnoreCase(nome).ifPresent(recurso -> {
            throw new BusinessException("Ja existe um recurso cadastrado com este nome.");
        });

        Recurso recurso = Recurso.builder()
                .id(UUID.randomUUID())
                .nome(nome)
                .descricao(trimOrNull(request.descricao()))
                .build();
        return recursoRepository.save(recurso);
    }

    @Transactional(readOnly = true)
    public Recurso findById(UUID id) {
        return recursoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recurso com id " + id + " nao encontrado."));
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

    private String trimOrNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}

