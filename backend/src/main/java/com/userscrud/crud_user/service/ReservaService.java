package com.userscrud.crud_user.service;

import com.userscrud.crud_user.dto.request.ReservaRequest;
import com.userscrud.crud_user.entity.Ambiente;
import com.userscrud.crud_user.entity.Notificacao;
import com.userscrud.crud_user.entity.Reserva;
import com.userscrud.crud_user.entity.ReservaHistorico;
import com.userscrud.crud_user.entity.ReservaStatus;
import com.userscrud.crud_user.entity.Usuario;
import com.userscrud.crud_user.entity.UsuarioPerfil;
import com.userscrud.crud_user.exception.BusinessException;
import com.userscrud.crud_user.exception.ResourceNotFoundException;
import com.userscrud.crud_user.repository.NotificacaoRepository;
import com.userscrud.crud_user.repository.ReservaHistoricoRepository;
import com.userscrud.crud_user.repository.ReservaRepository;
import com.userscrud.crud_user.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private static final List<ReservaStatus> STATUSES_QUE_OCUPAM_AMBIENTE = List.of(ReservaStatus.PENDENTE, ReservaStatus.APROVADA);

    private final ReservaRepository reservaRepository;
    private final ReservaHistoricoRepository reservaHistoricoRepository;
    private final NotificacaoRepository notificacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AmbienteService ambienteService;
    private final RegraService regraService;

    @Transactional(readOnly = true)
    public List<Reserva> listarReservas(ReservaStatus status, UUID ambienteId, LocalDate data) {
        Usuario usuario = usuarioAutenticado();
        Specification<Reserva> spec = Specification.where(null);

        if (isProfessor(usuario)) {
            spec = spec.and((root, query, builder) -> builder.equal(root.get("solicitante").get("id"), usuario.getId()));
        } else if (isGestor(usuario) && !regraService.isAdmin(usuario)) {
            spec = spec.and((root, query, builder) -> builder.equal(
                    builder.lower(root.get("ambiente").get("territorioCampus")),
                    usuario.getTerritorioCampus().trim().toLowerCase()
            ));
        }

        if (status != null) {
            spec = spec.and((root, query, builder) -> builder.equal(root.get("status"), status));
        }

        if (ambienteId != null) {
            spec = spec.and((root, query, builder) -> builder.equal(root.get("ambiente").get("id"), ambienteId));
        }

        if (data != null) {
            OffsetDateTime inicioDia = data.atStartOfDay().atOffset(ZoneOffset.UTC);
            OffsetDateTime fimDia = data.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC);
            spec = spec.and((root, query, builder) -> builder.and(
                    builder.lessThan(root.get("inicioEm"), fimDia),
                    builder.greaterThan(root.get("fimEm"), inicioDia)
            ));
        }

        return reservaRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "inicioEm"));
    }

    @Transactional(readOnly = true)
    public Reserva visualizarReserva(UUID id) {
        Reserva reserva = findById(id);
        validarAcessoReserva(reserva, usuarioAutenticado());
        return reserva;
    }

    @Transactional
    public Reserva solicitarReserva(ReservaRequest request) {
        Usuario professor = usuarioAutenticado();
        if (!isProfessor(professor)) {
            throw new AccessDeniedException("Somente professores podem solicitar reservas.");
        }

        Ambiente ambiente = validarDadosReserva(request, null);
        Reserva reserva = Reserva.builder()
                .solicitante(professor)
                .ambiente(ambiente)
                .inicioEm(request.inicioEm())
                .fimEm(request.fimEm())
                .publicoPrevisto(request.publicoPrevisto())
                .finalidade(request.finalidade().trim())
                .status(ReservaStatus.PENDENTE)
                .build();

        Reserva saved = reservaRepository.save(reserva);
        registrarHistorico(saved, null, ReservaStatus.PENDENTE, professor, "Solicitacao de reserva registrada.");
        notificarGestores(saved, "Nova solicitacao de reserva", "Existe uma nova reserva aguardando analise.");
        return saved;
    }

    @Transactional
    public Reserva editarReserva(UUID id, ReservaRequest request) {
        Usuario professor = usuarioAutenticado();
        Reserva reserva = findById(id);
        validarAcessoReserva(reserva, professor);
        validarReservaEditavel(reserva);

        Ambiente ambiente = validarDadosReserva(request, id);
        ReservaStatus statusAnterior = reserva.getStatus();
        reserva.setAmbiente(ambiente);
        reserva.setInicioEm(request.inicioEm());
        reserva.setFimEm(request.fimEm());
        reserva.setPublicoPrevisto(request.publicoPrevisto());
        reserva.setFinalidade(request.finalidade().trim());
        reserva.setStatus(ReservaStatus.PENDENTE);
        reserva.setAprovador(null);
        reserva.setMotivoRejeicao(null);

        Reserva saved = reservaRepository.save(reserva);
        registrarHistorico(saved, statusAnterior, ReservaStatus.PENDENTE, professor, "Reserva editada e enviada para nova analise.");
        notificarGestores(saved, "Reserva editada", "Uma reserva foi alterada e aguarda analise.");
        return saved;
    }

    @Transactional
    public Reserva cancelarReserva(UUID id, String motivo) {
        Usuario professor = usuarioAutenticado();
        Reserva reserva = findById(id);
        validarAcessoReserva(reserva, professor);
        validarReservaCancelavel(reserva);

        ReservaStatus statusAnterior = reserva.getStatus();
        reserva.setStatus(ReservaStatus.CANCELADA);
        reserva.setMotivoRejeicao(trimOrNull(motivo));
        Reserva saved = reservaRepository.save(reserva);
        registrarHistorico(saved, statusAnterior, ReservaStatus.CANCELADA, professor, descricaoComJustificativa("Reserva cancelada.", motivo));
        return saved;
    }

    @Transactional
    public Reserva aprovarReserva(UUID id) {
        Usuario gestor = usuarioAutenticado();
        Reserva reserva = findById(id);
        validarGestor(gestor);
        regraService.validarAcessoAoAmbiente(gestor, reserva.getAmbiente());
        validarPendente(reserva);
        verificarDisponibilidade(reserva.getAmbiente().getId(), reserva.getInicioEm(), reserva.getFimEm(), reserva.getId());
        regraService.validarReservaPermitida(reserva.getAmbiente(), reserva.getSolicitante(), reserva.getInicioEm(), reserva.getFimEm());

        reserva.setAprovador(gestor);
        ReservaStatus statusAnterior = reserva.getStatus();
        reserva.setStatus(ReservaStatus.APROVADA);
        Reserva saved = reservaRepository.save(reserva);
        registrarHistorico(saved, statusAnterior, ReservaStatus.APROVADA, gestor, "Reserva aprovada pelo gestor.");
        notificacaoRepository.marcarAlertaPendenteComoLido(saved.getId());
        notificarUsuario(saved.getSolicitante(), "Reserva aprovada", "Sua solicitacao de reserva foi aprovada.");
        return saved;
    }

    @Transactional
    public Reserva reprovarReserva(UUID id, String justificativa) {
        Usuario gestor = usuarioAutenticado();
        Reserva reserva = findById(id);
        validarGestor(gestor);
        regraService.validarAcessoAoAmbiente(gestor, reserva.getAmbiente());
        validarPendente(reserva);

        ReservaStatus statusAnterior = reserva.getStatus();
        reserva.setAprovador(gestor);
        reserva.setMotivoRejeicao(justificativa.trim());
        reserva.setStatus(ReservaStatus.REPROVADA);
        Reserva saved = reservaRepository.save(reserva);
        registrarHistorico(saved, statusAnterior, ReservaStatus.REPROVADA, gestor, descricaoComJustificativa("Reserva reprovada.", justificativa));
        notificacaoRepository.marcarAlertaPendenteComoLido(saved.getId());
        notificarUsuario(saved.getSolicitante(), "Reserva reprovada", "Sua solicitacao de reserva foi reprovada. Justificativa: " + justificativa.trim());
        return saved;
    }

    private Ambiente validarDadosReserva(ReservaRequest request, UUID ignoredReservaId) {
        if (!request.fimEm().isAfter(request.inicioEm())) {
            throw new BusinessException("Horario final deve ser posterior ao horario inicial.");
        }

        if (request.inicioEm().isBefore(OffsetDateTime.now())) {
            throw new BusinessException("Data e horario da reserva nao podem estar no passado.");
        }

        Ambiente ambiente = ambienteService.findById(request.ambienteId());
        if (!ambiente.isAtivo()) {
            throw new BusinessException("Ambiente inativo nao esta disponivel para reserva.");
        }

        if (request.publicoPrevisto() != null && request.publicoPrevisto() > ambiente.getCapacidade()) {
            throw new BusinessException("Publico previsto excede a capacidade do ambiente selecionado.");
        }

        verificarDisponibilidade(ambiente.getId(), request.inicioEm(), request.fimEm(), ignoredReservaId);
        regraService.validarReservaPermitida(ambiente, usuarioAutenticado(), request.inicioEm(), request.fimEm());
        return ambiente;
    }

    private void verificarDisponibilidade(UUID ambienteId, OffsetDateTime inicioEm, OffsetDateTime fimEm, UUID ignoredReservaId) {
        boolean indisponivel = !reservaRepository.findReservasConflitantes(
                ambienteId,
                inicioEm,
                fimEm,
                STATUSES_QUE_OCUPAM_AMBIENTE,
                ignoredReservaId
        ).isEmpty();

        if (indisponivel) {
            throw new BusinessException("Ambiente nao esta disponivel no periodo selecionado.");
        }
    }

    private Reserva findById(UUID id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva com id " + id + " nao encontrada."));
    }

    private Usuario usuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !StringUtils.hasText(authentication.getName())) {
            throw new AccessDeniedException("Usuario autenticado nao identificado.");
        }
        return usuarioRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario autenticado nao encontrado."));
    }

    private void validarAcessoReserva(Reserva reserva, Usuario usuario) {
        if (regraService.isAdmin(usuario)) {
            return;
        }
        if (isGestor(usuario)) {
            regraService.validarAcessoAoAmbiente(usuario, reserva.getAmbiente());
            return;
        }
        if (reserva.getSolicitante() == null || !reserva.getSolicitante().getId().equals(usuario.getId())) {
            throw new ResourceNotFoundException("Reserva nao encontrada ou indisponivel para o usuario autenticado.");
        }
    }

    private void validarReservaEditavel(Reserva reserva) {
        if (!List.of(ReservaStatus.PENDENTE, ReservaStatus.APROVADA).contains(reserva.getStatus())) {
            throw new BusinessException("Reserva nao pode ser editada na situacao atual.");
        }
        if (!reserva.getInicioEm().isAfter(OffsetDateTime.now())) {
            throw new BusinessException("Reserva em andamento ou passada nao pode ser editada.");
        }
    }

    private void validarReservaCancelavel(Reserva reserva) {
        if (!List.of(ReservaStatus.PENDENTE, ReservaStatus.APROVADA).contains(reserva.getStatus())) {
            throw new BusinessException("Reserva nao pode ser cancelada na situacao atual.");
        }
        if (!reserva.getInicioEm().isAfter(OffsetDateTime.now())) {
            throw new BusinessException("Reserva passada nao pode ser cancelada.");
        }
    }

    private void validarPendente(Reserva reserva) {
        if (reserva.getStatus() != ReservaStatus.PENDENTE) {
            throw new BusinessException("Apenas reservas pendentes podem ser analisadas.");
        }
    }

    private void validarGestor(Usuario usuario) {
        if (!isGestor(usuario) && !regraService.isAdmin(usuario)) {
            throw new AccessDeniedException("Somente gestores podem analisar reservas.");
        }
    }

    private boolean isProfessor(Usuario usuario) {
        return usuario.getPerfil() == UsuarioPerfil.PROFESSOR;
    }

    private boolean isGestor(Usuario usuario) {
        return usuario.getPerfil() == UsuarioPerfil.GESTOR;
    }

    private void registrarHistorico(Reserva reserva, ReservaStatus statusAnterior, ReservaStatus novoStatus, Usuario usuario, String descricao) {
        String acao = statusAnterior == null ? "CRIACAO" : statusAnterior + "_PARA_" + novoStatus;
        reservaHistoricoRepository.save(ReservaHistorico.builder()
                .reservaId(reserva.getId())
                .acao(acao)
                .usuarioId(usuario.getId())
                .descricao(descricao)
                .build());
    }

    private void notificarGestores(Reserva reserva, String titulo, String mensagem) {
        usuarioRepository.findByPerfilAndAtivoTrue(UsuarioPerfil.GESTOR)
                .forEach(gestor -> notificarUsuario(gestor, reserva, "RESERVA_PENDENTE", titulo, mensagem));
    }

    private void notificarUsuario(Usuario usuario, String titulo, String mensagem) {
        notificarUsuario(usuario, null, "RESERVA", titulo, mensagem);
    }

    private void notificarUsuario(Usuario usuario, Reserva reserva, String evento, String titulo, String mensagem) {
        if (usuario == null) {
            return;
        }
        notificacaoRepository.save(Notificacao.builder()
                .tipo("INTERNA")
                .evento(evento)
                .destinatarioUsuarioId(usuario.getId())
                .reservaId(reserva == null ? null : reserva.getId())
                .titulo(titulo)
                .mensagem(mensagem)
                .status("NAO_LIDA")
                .build());
    }

    private String descricaoComJustificativa(String prefixo, String justificativa) {
        String valor = trimOrNull(justificativa);
        return valor == null ? prefixo : prefixo + " Justificativa: " + valor;
    }

    private String trimOrNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
