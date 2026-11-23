package com.userscrud.crud_user.service;

import com.userscrud.crud_user.dto.request.RegraRequest;
import com.userscrud.crud_user.entity.Ambiente;
import com.userscrud.crud_user.entity.Regra;
import com.userscrud.crud_user.entity.RegraTipo;
import com.userscrud.crud_user.entity.Usuario;
import com.userscrud.crud_user.entity.UsuarioPerfil;
import com.userscrud.crud_user.exception.BusinessException;
import com.userscrud.crud_user.exception.ResourceNotFoundException;
import com.userscrud.crud_user.repository.RegraRepository;
import com.userscrud.crud_user.repository.UsuarioRepository;
import java.time.OffsetDateTime;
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
public class RegraService {

    private final RegraRepository regraRepository;
    private final UsuarioRepository usuarioRepository;
    private final AmbienteService ambienteService;
    private final CursoService cursoService;

    @Transactional(readOnly = true)
    public List<Regra> listarRegras(Boolean ativo, UUID ambienteId, String tipo) {
        Usuario usuario = usuarioAutenticado();
        validarAdministradorDeRegras(usuario);

        Specification<Regra> spec = Specification.where(null);
        if (ativo != null) {
            spec = spec.and((root, query, builder) -> builder.equal(root.get("ativo"), ativo));
        }
        if (ambienteId != null) {
            spec = spec.and((root, query, builder) -> builder.equal(root.get("ambiente").get("id"), ambienteId));
        }
        if (StringUtils.hasText(tipo)) {
            RegraTipo tipoRegra = parseTipo(tipo);
            spec = spec.and((root, query, builder) -> builder.equal(root.get("tipo"), tipoRegra));
        }
        if (isGestor(usuario)) {
            spec = spec.and((root, query, builder) -> builder.equal(
                    builder.lower(root.get("ambiente").get("territorioCampus")),
                    usuario.getTerritorioCampus().trim().toLowerCase()
            ));
        }

        return regraRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "inicioEm"));
    }

    @Transactional(readOnly = true)
    public Regra visualizarRegra(UUID id) {
        Usuario usuario = usuarioAutenticado();
        validarAdministradorDeRegras(usuario);
        Regra regra = findById(id);
        validarAcessoAoAmbiente(usuario, regra.getAmbiente());
        return regra;
    }

    @Transactional
    public Regra criarRegra(RegraRequest request) {
        Usuario usuario = usuarioAutenticado();
        validarAdministradorDeRegras(usuario);
        Ambiente ambiente = validarDadosRegra(request, usuario);
        Regra regra = Regra.builder()
                .tipo(parseTipo(request.tipo()))
                .ambiente(ambiente)
                .curso(normalizarCurso(request))
                .descricao(trimOrNull(request.descricao()))
                .inicioEm(request.inicioEm())
                .fimEm(request.fimEm())
                .ativo(request.ativo() == null ? true : request.ativo())
                .build();
        return regraRepository.save(regra);
    }

    @Transactional
    public Regra atualizarRegra(UUID id, RegraRequest request) {
        Usuario usuario = usuarioAutenticado();
        validarAdministradorDeRegras(usuario);
        Regra regra = findById(id);
        validarAcessoAoAmbiente(usuario, regra.getAmbiente());
        Ambiente ambiente = validarDadosRegra(request, usuario);

        regra.setTipo(parseTipo(request.tipo()));
        regra.setAmbiente(ambiente);
        regra.setCurso(normalizarCurso(request));
        regra.setDescricao(trimOrNull(request.descricao()));
        regra.setInicioEm(request.inicioEm());
        regra.setFimEm(request.fimEm());
        regra.setAtivo(request.ativo() == null ? regra.getAtivo() : request.ativo());
        return regraRepository.save(regra);
    }

    @Transactional
    public Regra inativarRegra(UUID id) {
        Usuario usuario = usuarioAutenticado();
        validarAdministradorDeRegras(usuario);
        Regra regra = findById(id);
        validarAcessoAoAmbiente(usuario, regra.getAmbiente());
        regra.setAtivo(false);
        return regraRepository.save(regra);
    }

    @Transactional
    public Regra ativarRegra(UUID id) {
        Usuario usuario = usuarioAutenticado();
        validarAdministradorDeRegras(usuario);
        Regra regra = findById(id);
        validarAcessoAoAmbiente(usuario, regra.getAmbiente());
        regra.setAtivo(true);
        return regraRepository.save(regra);
    }

    @Transactional(readOnly = true)
    public void validarReservaPermitida(Ambiente ambiente, Usuario solicitante, OffsetDateTime inicioEm, OffsetDateTime fimEm) {
        List<Regra> regras = regraRepository.findRegrasAtivasNoPeriodo(ambiente.getId(), inicioEm, fimEm);
        for (Regra regra : regras) {
            if (regra.getTipo() == RegraTipo.BLOQUEIO_INSTITUCIONAL) {
                throw new BusinessException("Reserva impedida por bloqueio institucional ativo: " + descricaoRegra(regra));
            }
            if (regra.getTipo() == RegraTipo.EXCLUSIVIDADE) {
                String cursoSolicitante = solicitante == null ? null : solicitante.getCurso();
                if (!StringUtils.hasText(cursoSolicitante) || !cursoSolicitante.trim().equalsIgnoreCase(regra.getCurso().trim())) {
                    throw new BusinessException("Reserva impedida por regra de exclusividade para o curso " + regra.getCurso() + ".");
                }
            }
        }
    }

    public void validarAcessoAoAmbiente(Usuario usuario, Ambiente ambiente) {
        if (isAdmin(usuario)) {
            return;
        }
        if (!isGestor(usuario)) {
            throw new AccessDeniedException("Somente administradores e gestores podem executar esta ação.");
        }
        if (!StringUtils.hasText(usuario.getTerritorioCampus())) {
            throw new AccessDeniedException("Gestor sem território/campus vinculado.");
        }
        if (!StringUtils.hasText(ambiente.getTerritorioCampus())
                || !usuario.getTerritorioCampus().trim().equalsIgnoreCase(ambiente.getTerritorioCampus().trim())) {
            throw new AccessDeniedException("Ambiente fora do território/campus do gestor.");
        }
    }

    public boolean isAdmin(Usuario usuario) {
        return usuario.getPerfil() == UsuarioPerfil.ADMIN;
    }

    public boolean isGestor(Usuario usuario) {
        return usuario.getPerfil() == UsuarioPerfil.GESTOR;
    }

    private Ambiente validarDadosRegra(RegraRequest request, Usuario usuario) {
        RegraTipo tipo = parseTipo(request.tipo());
        if (!request.fimEm().isAfter(request.inicioEm())) {
            throw new BusinessException("Fim da vigência deve ser posterior ao início.");
        }
        if (tipo == RegraTipo.EXCLUSIVIDADE && !StringUtils.hasText(request.curso())) {
            throw new BusinessException("Curso é obrigatório para regras de exclusividade.");
        }
        if (tipo == RegraTipo.BLOQUEIO_INSTITUCIONAL && StringUtils.hasText(request.curso())) {
            throw new BusinessException("Bloqueio institucional não deve possuir curso associado.");
        }
        Ambiente ambiente = ambienteService.findById(request.ambienteId());
        validarAcessoAoAmbiente(usuario, ambiente);
        return ambiente;
    }

    private void validarAdministradorDeRegras(Usuario usuario) {
        if (!isAdmin(usuario) && !isGestor(usuario)) {
            throw new AccessDeniedException("Somente administradores e gestores podem administrar regras.");
        }
        if (isGestor(usuario) && !StringUtils.hasText(usuario.getTerritorioCampus())) {
            throw new AccessDeniedException("Gestor sem território/campus vinculado.");
        }
    }

    private Regra findById(UUID id) {
        return regraRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Regra com id " + id + " não encontrada."));
    }

    private Usuario usuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !StringUtils.hasText(authentication.getName())) {
            throw new AccessDeniedException("Usuário autenticado não identificado.");
        }
        return usuarioRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário autenticado não encontrado."));
    }

    private RegraTipo parseTipo(String tipo) {
        try {
            return RegraTipo.valueOf(tipo.trim().toUpperCase());
        } catch (RuntimeException exception) {
            throw new BusinessException("Tipo de regra deve ser EXCLUSIVIDADE ou BLOQUEIO_INSTITUCIONAL.");
        }
    }

    private String normalizarCurso(RegraRequest request) {
        return parseTipo(request.tipo()) == RegraTipo.EXCLUSIVIDADE ? cursoService.vincularPorNome(request.curso()) : null;
    }

    private String descricaoRegra(Regra regra) {
        return StringUtils.hasText(regra.getDescricao()) ? regra.getDescricao() : regra.getTipo().name();
    }

    private String trimOrNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
