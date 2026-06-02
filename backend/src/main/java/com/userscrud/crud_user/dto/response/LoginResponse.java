package com.userscrud.crud_user.dto.response;

public record LoginResponse(String accessToken, String tokenType, AuthUsuarioResponse usuario) {
}

