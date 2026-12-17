package com.io.github.cawodevelopment.user_service.mappers;

import com.io.github.cawodevelopment.user_service.dto.RegisterRequest;
import com.io.github.cawodevelopment.user_service.dto.UserResponse;
import com.io.github.cawodevelopment.user_service.entities.User;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

import static com.io.github.cawodevelopment.user_service.entities.Role.USER;

@Component
public class UserMapper {

    public UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedDate()
        );
    }

    public User toUser(RegisterRequest request, String encodedPassword) {
        User user = new User();
        user.setEmail(request.email());
        user.setPassword(encodedPassword);
        user.setRole(USER);
        user.setCreatedDate(LocalDate.now());
        return user;
    }
}
