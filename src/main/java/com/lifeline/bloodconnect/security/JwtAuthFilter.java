package com.lifeline.bloodconnect.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION); // the filter checks the Authorization header for a Bearer token. If the header is missing or doesn't start with "Bearer ", it continues the filter chain without authentication. If a valid token is present, it extracts the phone number from the token, loads the user details, and sets the authentication in the security context. If any exceptions occur (e.g., invalid token, user not found), it clears the security context and continues the filter chain.

        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);   // no token: continue anonymously as public endpoints are allowed
            return;
        }

        try {
            Claims claims = jwtService.parse(header.substring(7)); // substring 7 remove "Bearer "
            String phone = claims.getSubject();

            if (phone != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails user = userDetailsService.loadUserByUsername(phone);
                if (user.isEnabled()) {
                    var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException ex) {
            // bad, expired, tampered token or deleted user: stay anonymous,
            // the entry point answers 401 if the URL needs authentication
            SecurityContextHolder.clearContext();
        }

        chain.doFilter(request, response);
    }
}