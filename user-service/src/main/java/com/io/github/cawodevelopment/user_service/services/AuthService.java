package com.io.github.cawodevelopment.user_service.services;

import com.io.github.cawodevelopment.user_service.dto.AuthResponse;
import com.io.github.cawodevelopment.user_service.dto.LoginRequest;
import com.io.github.cawodevelopment.user_service.dto.RegisterRequest;
import com.io.github.cawodevelopment.user_service.entities.User;
import com.io.github.cawodevelopment.user_service.mappers.AuthMapper;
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
    private final AuthMapper authMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            AuthMapper authMapper,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.authMapper = authMapper;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registerUser(RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }

        String encodedPassword = passwordEncoder.encode(registerRequest.password());
        User user = userMapper.toUser(registerRequest, encodedPassword);
        User savedUser = userRepository.save(user);

        String accessToken = jwtService.generateToken(savedUser);
        return authMapper.toAuthResponse(savedUser, accessToken);
    }

    @Transactional(readOnly = true)
    public AuthResponse loginUser(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(loginRequest.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        String accessToken = jwtService.generateToken(user);
        return authMapper.toAuthResponse(user, accessToken);
    }
}
