package com.clinisys.gestionpro.controller;

import com.clinisys.gestionpro.config.JwtUtils;
import com.clinisys.gestionpro.dto.response.JwtResponse;
import com.clinisys.gestionpro.dto.request.LoginRequest;
import com.clinisys.gestionpro.entity.User;
import com.clinisys.gestionpro.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService           userService;
    private final JwtUtils              jwtUtils;

    // ── LOGIN — public ────────────────────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
            SecurityContextHolder.getContext().setAuthentication(auth);

            User user = userService.findByEmail(req.getEmail());

            // Block PENDING users from logging in
            if (user.getStatus() == User.Status.PENDING) {
                return ResponseEntity.status(403)
                        .body("Votre compte est en attente d'activation par l'administrateur.");
            }

            String jwt    = jwtUtils.generateJwtToken(req.getEmail());
            String status = user.getStatus().name();
            String role   = user.getRole() != null ? user.getRole().name() : "";

            return ResponseEntity.ok(new JwtResponse(jwt, "Bearer", status, role));

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body("Email ou mot de passe incorrect");
        }
    }

    // NOTE: /api/auth/register is intentionally removed.
    // Account creation is done by ADMIN via POST /api/utilisateurs
}