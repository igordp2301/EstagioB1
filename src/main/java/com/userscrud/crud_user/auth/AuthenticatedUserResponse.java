package com.userscrud.crud_user.auth;

import com.userscrud.crud_user.user.User;
import com.userscrud.crud_user.user.UserRole;

public record AuthenticatedUserResponse(
        Long id,
        String name,
        String email,
        UserRole role,
        String campus
) {

    public static AuthenticatedUserResponse from(User user) {
        return new AuthenticatedUserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCampus()
        );
    }
}
