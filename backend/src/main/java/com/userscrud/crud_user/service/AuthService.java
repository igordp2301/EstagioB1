package com.userscrud.crud_user.service;

import com.userscrud.crud_user.dto.request.LoginRequest;
import com.userscrud.crud_user.dto.response.AuthUsuarioResponse;
import com.userscrud.crud_user.dto.response.LoginResponse;
import com.userscrud.crud_user.entity.Usuario;
import com.userscrud.crud_user.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.senha())
        );
        Usuario usuario = usuarioService.autenticarUsuarios(request.email());
        String accessToken = jwtService.generateToken(usuario.getEmail());
        return new LoginResponse(accessToken, "Bearer", AuthUsuarioResponse.from(usuario));
    }
}

