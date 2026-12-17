package com.io.github.cawodevelopment.user_service.mappers;

import com.io.github.cawodevelopment.user_service.dto.AuthResponse;
import com.io.github.cawodevelopment.user_service.dto.RegisterRequest;
import com.io.github.cawodevelopment.user_service.entities.User;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class AuthMapper {
    public AuthResponse toAuthResponse(User user, String accessToken) {
        return new AuthResponse(accessToken);
    }
}
