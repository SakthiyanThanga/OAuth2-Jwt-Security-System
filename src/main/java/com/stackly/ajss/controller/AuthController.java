package com.stackly.ajss.controller;

import com.stackly.ajss.dto.AuthResponse;
import com.stackly.ajss.dto.LoginRequest;
import com.stackly.ajss.dto.RefreshRequest;
import com.stackly.ajss.dto.RegisterRequest;
import com.stackly.ajss.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public String register(
            @RequestBody RegisterRequest request
    ){

        return authService.register(request);

    }

    @PostMapping("/login")
    public AuthResponse login(
            @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(
            @RequestBody RefreshRequest request
    ) {

        return authService.refresh(
                request.getRefreshToken()
        );
    }

    @PostMapping("/logout")
    public String logout(
            @RequestHeader("Authorization")
            String token
    ) {

        authService.logout(token.substring(7));

        return "Logged out successfully";
    }
}