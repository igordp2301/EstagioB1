package com.userscrud.crud_user.service;

import com.userscrud.crud_user.entity.Notificacao;
import com.userscrud.crud_user.entity.Usuario;
import com.userscrud.crud_user.exception.ResourceNotFoundException;
import com.userscrud.crud_user.repository.NotificacaoRepository;
import com.userscrud.crud_user.repository.UsuarioRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<Notificacao> listarNaoLidas() {
        return notificacaoRepository.findByDestinatarioUsuarioIdOrderByCriadaEmDesc(usuarioAutenticado().getId());
    }

    @Transactional
    public void marcarComoLidas() {
        notificacaoRepository.marcarComoLidas(usuarioAutenticado().getId());
    }

    private Usuario usuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !StringUtils.hasText(authentication.getName())) {
            throw new AccessDeniedException("Usuario autenticado nao identificado.");
        }
        return usuarioRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario autenticado nao encontrado."));
    }
}