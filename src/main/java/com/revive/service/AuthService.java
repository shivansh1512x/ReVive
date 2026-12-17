package com.revive.service;

import com.revive.dto.*;
import com.revive.entity.User;
import com.revive.repository.UserRepository;
import com.revive.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder encoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.users = users; this.encoder = encoder;
        this.authenticationManager = authenticationManager; this.jwtService = jwtService;
    }
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) throw new IllegalArgumentException("Email is already registered.");
        User user = users.save(new User(request.name().trim(), email, encoder.encode(request.password())));
        return response(user);
    }
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        User user = users.findByEmailIgnoreCase(email).orElseThrow();
        return response(user);
    }
    private AuthResponse response(User user) {
        return new AuthResponse(jwtService.generateToken(user.getEmail()), "Bearer",
            user.getId(), user.getName(), user.getEmail());
    }
}
