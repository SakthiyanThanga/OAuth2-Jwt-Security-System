package com.stackly.ajss.service;

import com.stackly.ajss.dto.AuthResponse;
import com.stackly.ajss.dto.LoginRequest;
import com.stackly.ajss.dto.RegisterRequest;
import com.stackly.ajss.entity.RefreshToken;
import com.stackly.ajss.entity.Role;
import com.stackly.ajss.entity.User;
import com.stackly.ajss.repository.RoleRepository;
import com.stackly.ajss.repository.UserRepository;
import com.stackly.ajss.security.CustomUserDetails;
import com.stackly.ajss.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;
    private final RedisBlacklistService blacklistService;
    private final AuditService auditService;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse login(
            LoginRequest request
    ) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        User user =
                userRepository
                        .findByUsername(
                                request.getUsername())
                        .orElseThrow();

        CustomUserDetails customUser =
                new CustomUserDetails(user);

        String accessToken =
                jwtService.generateToken(customUser);

        String refreshToken =
                refreshTokenService
                        .createToken(user)
                        .getToken();

        auditService.log(
                request.getUsername(),
                "LOGIN_SUCCESS"
        );

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public AuthResponse refresh(
            String refreshToken
    ) {

        RefreshToken token =
                refreshTokenService
                        .verifyToken(refreshToken);

        User user = token.getUser();

        String accessToken =
                jwtService.generateToken(
                        new CustomUserDetails(user)
                );

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public void logout(
            String token
    ) {

//        blacklistService.blacklistToken(
//                token,
//                900000
//        );

        auditService.log(
                jwtService.extractUsername(token),
                "LOGOUT"
        );
    }
    public String register(
            RegisterRequest request
    ) {

        if(userRepository.findByUsername(request.getUsername()).isPresent()) {
            return "Username already exists";
        }


        Role userRole =
                roleRepository.findByRoleName("ROLE_USER")
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "ROLE_USER not found"
                                ));


        User user = User.builder()
                .username(request.getUsername())
                .password(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )
                .tenantId(request.getTenantId())
                .roles(Set.of(userRole))
                .build();


        userRepository.save(user);


        return "User registered successfully";
    }
}