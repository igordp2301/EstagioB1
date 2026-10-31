package com.userscrud.crud_user.service;

import com.userscrud.crud_user.dto.request.AmbienteRequest;
import com.userscrud.crud_user.dto.response.DisponibilidadeResponse;
import com.userscrud.crud_user.entity.Ambiente;
import com.userscrud.crud_user.entity.Reserva;
import com.userscrud.crud_user.exception.BusinessException;
import com.userscrud.crud_user.exception.ResourceNotFoundException;
import com.userscrud.crud_user.repository.AmbienteRepository;
import com.userscrud.crud_user.repository.ReservaRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AmbienteService {

    private final AmbienteRepository ambienteRepository;
    private final ReservaRepository reservaRepository;
    private final RecursoService recursoService;

    @Transactional(readOnly = true)
    public List<Ambiente> visualizarAmbientes() {
        return findAmbientes(true, null, null, null, null);
    }

    @Transactional(readOnly = true)
    public List<Ambiente> visualizarAmbientes(Boolean ativo, String nome, String tipo, String campus, UUID recursoId) {
        return findAmbientes(ativo, nome, tipo, campus, recursoId);
    }

    @Transactional
    public Ambiente cadastrarAmbientes(AmbienteRequest request) {
        return createAmbientes(enviarDadosAmbientes(request));
    }

    public AmbienteRequest enviarDadosAmbientes(AmbienteRequest request) {
        return request;
    }

    @Transactional
    public Ambiente createAmbientes(AmbienteRequest request) {
        validarAlteracoes(request);
        validarUnicidade(request, null);
        Ambiente ambiente = Ambiente.builder()
                .nome(request.nome().trim())
                .tipo(request.tipo().trim())
                .capacidade(request.capacidade())
                .territorioCampus(trimOrNull(request.territorioCampus()))
                .recursos(recursoService.findAllByIds(request.recursoIds()))
                .observacoes(trimOrNull(request.observacoes()))
                .build();
        return ambienteRepository.save(ambiente);
    }

    @Transactional(readOnly = true)
    public List<Ambiente> findAmbientes() {
        return ambienteRepository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public List<Ambiente> findAmbientes(Boolean ativo, String nome, String tipo, String campus, UUID recursoId) {
        Specification<Ambiente> spec = Specification.where(null);

        if (ativo != null) {
            spec = spec.and((root, query, builder) -> builder.equal(root.get("ativo"), ativo));
        }

        if (StringUtils.hasText(nome)) {
            String termo = "%" + nome.trim().toLowerCase() + "%";
            spec = spec.and((root, query, builder) -> builder.like(builder.lower(root.get("nome")), termo));
        }

        if (StringUtils.hasText(tipo)) {
            String termo = "%" + tipo.trim().toLowerCase() + "%";
            spec = spec.and((root, query, builder) -> builder.like(builder.lower(root.get("tipo")), termo));
        }

        if (StringUtils.hasText(campus)) {
            String termo = "%" + campus.trim().toLowerCase() + "%";
            spec = spec.and((root, query, builder) -> builder.like(builder.lower(root.get("territorioCampus")), termo));
        }

        if (recursoId != null) {
            spec = spec.and((root, query, builder) -> {
                query.distinct(true);
                return builder.equal(root.join("recursos").get("id"), recursoId);
            });
        }

        return ambienteRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "nome"));
    }

    @Transactional(readOnly = true)
    public Ambiente findById(UUID id) {
        return ambienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ambiente com id " + id + " não encontrado."));
    }

    @Transactional
    public Ambiente updateAmbientes(UUID id, AmbienteRequest request) {
        return atualizarAmbientes(id, request);
    }

    @Transactional
    public Ambiente atualizarAmbientes(UUID id, AmbienteRequest request) {
        validarAlteracoes(request);
        validarUnicidade(request, id);
        Ambiente ambiente = findById(id);
        ambiente.setNome(request.nome().trim());
        ambiente.setTipo(request.tipo().trim());
        ambiente.setCapacidade(request.capacidade());
        ambiente.setTerritorioCampus(trimOrNull(request.territorioCampus()));
        ambiente.setRecursos(recursoService.findAllByIds(request.recursoIds()));
        ambiente.setObservacoes(trimOrNull(request.observacoes()));
        return ambienteRepository.save(ambiente);
    }

    public void validarAlteracoes(AmbienteRequest request) {
        if (request.capacidade() == null || request.capacidade() < 1) {
            exibirErros("Capacidade deve ser maior que zero.");
        }
    }

    private void validarUnicidade(AmbienteRequest request, UUID id) {
        String nome = request.nome().trim();
        if (ambienteRepository.existsDuplicate(nome, id)) {
            exibirErros("Já existe um ambiente cadastrado com este nome.");
        }
    }

    public void exibirErros(String message) {
        throw new BusinessException(message);
    }

    @Transactional
    public Ambiente inativarAmbientes(UUID id) {
        Ambiente ambiente = findById(id);
        ambiente.setAtivo(false);
        return ambienteRepository.save(ambiente);
    }

    @Transactional
    public Ambiente ativarAmbientes(UUID id) {
        Ambiente ambiente = findById(id);
        ambiente.setAtivo(true);
        return ambienteRepository.save(ambiente);
    }

    @Transactional(readOnly = true)
    public DisponibilidadeResponse verificarDisponibilidade(UUID id) {
        Ambiente ambiente = findById(id);
        boolean disponivel = ambiente.isAtivo();
        String message = disponivel ? "Ambiente disponível." : "Ambiente inativo não está disponível.";
        return new DisponibilidadeResponse(id, disponivel, message);
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarReservas(UUID id) {
        findById(id);
        return reservaRepository.findByAmbienteId(id);
    }

    private String trimOrNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
