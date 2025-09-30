package com.mvp.api.auth;

import com.mvp.api.auth.dto.AuthResponse;
import com.mvp.api.auth.dto.LoginRequest;
import com.mvp.api.auth.dto.MeResponse;
import com.mvp.api.security.JwtService;
import com.mvp.api.user.User;
import com.mvp.api.user.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Value("${app.jwt.expiration-minutes}")
    private long expirationMinutes;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password()));
        SecurityContextHolder.getContext().setAuthentication(auth);

        var user = (User) auth.getPrincipal();
        var claims = Map.of(
                "uid", user.getId(),
                "roles", user.getAuthorities().stream().map(a -> a.getAuthority()).toList()
        );
        String token = jwtService.generateToken(user, claims);
        return ResponseEntity.ok(new AuthResponse(token, "Bearer", expirationMinutes * 60));
    }

    @GetMapping("/me")
    public MeResponse me(Authentication authentication) {
        var user = (User) authentication.getPrincipal();
        var roles = user.getAuthorities().stream().map(a -> a.getAuthority()).collect(Collectors.toSet());
        return new MeResponse(user.getId(), user.getUsername(), user.getEmail(), roles);
    }
}
