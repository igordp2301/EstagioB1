package com.userscrud.crud_user.auth;

import com.userscrud.crud_user.security.JwtService;
import com.userscrud.crud_user.user.User;
import com.userscrud.crud_user.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userService.findByEmail(request.email());
        String accessToken = jwtService.generateToken(user.getEmail());

        return new AuthResponse(accessToken, "Bearer", AuthenticatedUserResponse.from(user));
    }
}
