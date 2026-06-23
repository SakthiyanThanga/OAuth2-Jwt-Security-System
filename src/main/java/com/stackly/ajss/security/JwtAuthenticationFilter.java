package com.stackly.ajss.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;

import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;


@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {


    private final JwtService jwtService;

    private final CustomUserDetailsService userService;


    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {


        String authHeader =
                request.getHeader("Authorization");


        System.out.println("AUTH HEADER : " + authHeader);


        if (authHeader == null ||
                !authHeader.startsWith("Bearer ")) {

            chain.doFilter(request, response);
            return;
        }


        String token =
                authHeader.substring(7);


        String username;


        try {

            username =
                    jwtService.extractUsername(token);

        } catch (Exception e) {

            System.out.println(
                    "JWT ERROR : " + e.getMessage()
            );

            chain.doFilter(request, response);
            return;
        }


        System.out.println(
                "USERNAME FROM TOKEN : " + username
        );


        if (username != null &&
                SecurityContextHolder
                        .getContext()
                        .getAuthentication() == null) {


            var userDetails =
                    userService.loadUserByUsername(username);


            System.out.println(
                    "AUTHORITIES : "
                            + userDetails.getAuthorities()
            );


            if (jwtService.validateToken(
                    token,
                    userDetails.getUsername())) {


                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );


                authToken.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );


                SecurityContextHolder
                        .getContext()
                        .setAuthentication(authToken);


                System.out.println(
                        "JWT AUTHENTICATION SUCCESS"
                );

            } else {

                System.out.println(
                        "JWT TOKEN INVALID"
                );
            }
        }


        chain.doFilter(request, response);
    }
}