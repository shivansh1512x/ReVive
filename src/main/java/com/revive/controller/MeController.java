package com.revive.controller;

import com.revive.dto.UserResponse;
import com.revive.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class MeController {
    private final UserRepository users;
    public MeController(UserRepository users) { this.users = users; }
    @GetMapping("/me")
    public UserResponse me(Authentication auth) {
        return UserResponse.from(users.findByEmailIgnoreCase(auth.getName()).orElseThrow());
    }
}
