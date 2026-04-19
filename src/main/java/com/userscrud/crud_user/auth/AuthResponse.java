package com.userscrud.crud_user.auth;

public record AuthResponse(
        String accessToken,
        String tokenType,
        AuthenticatedUserResponse user
) {
}
