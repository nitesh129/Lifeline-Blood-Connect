package com.lifeline.bloodconnect.service;

import com.lifeline.bloodconnect.dto.response.AuthResponse;
import com.lifeline.bloodconnect.dto.request.LoginRequest;
import com.lifeline.bloodconnect.exception.PhoneNotVerifiedException;
import com.lifeline.bloodconnect.security.JwtService;
import com.lifeline.bloodconnect.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        // Throws BadCredentialsException on a wrong phone or password -> 401
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.phone(), request.password()));

        UserDetailsImpl user = (UserDetailsImpl) auth.getPrincipal();

        // Checked AFTER the password, so an unverified status is only revealed to someone who knows it
        if (!user.isPhoneVerified()) {
            throw new PhoneNotVerifiedException();
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs() / 1000,
                user.getId(), user.getRole().name());
    }
}