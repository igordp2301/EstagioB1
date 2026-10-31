package com.userscrud.crud_user.security;

import com.userscrud.crud_user.entity.Usuario;
import com.userscrud.crud_user.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));

        if (!usuario.isAtivo()) {
            throw new UsernameNotFoundException("Usuário inativo.");
        }

        String perfil = usuario.getPerfil() == null ? "SEM_PERFIL" : usuario.getPerfil().name();

        return org.springframework.security.core.userdetails.User.builder()
                .username(usuario.getEmail())
                .password(usuario.getSenhaHash())
                .authorities(new SimpleGrantedAuthority("ROLE_" + perfil))
                .disabled(!usuario.isAtivo())
                .build();
    }
}
