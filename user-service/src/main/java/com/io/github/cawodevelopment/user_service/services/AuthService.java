package com.io.github.cawodevelopment.user_service.services;

import com.io.github.cawodevelopment.user_service.dto.AuthResponse;
import com.io.github.cawodevelopment.user_service.dto.LoginRequest;
import com.io.github.cawodevelopment.user_service.dto.RegisterRequest;
import com.io.github.cawodevelopment.user_service.entities.User;
import com.io.github.cawodevelopment.user_service.mappers.UserMapper;
import com.io.github.cawodevelopment.user_service.repositories.UserRepository;
import com.io.github.cawodevelopment.user_service.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public String registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }

        String encodedPassword = passwordEncoder.encode(request.password());
        User user = userMapper.toUser(request, encodedPassword);
        User savedUser = userRepository.save(user);

        String accessToken = jwtService.generateToken(savedUser);
        return accessToken;
    }

    @Transactional(readOnly = true)
    public String loginUser(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        String accessToken = jwtService.generateToken(user);
        return accessToken;
    }
}
