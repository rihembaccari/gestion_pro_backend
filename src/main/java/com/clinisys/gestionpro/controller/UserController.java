package com.clinisys.gestionpro.controller;

import com.clinisys.gestionpro.dto.request.CreateUserRequest;
import com.clinisys.gestionpro.dto.UserDTO;
import com.clinisys.gestionpro.entity.User;
import com.clinisys.gestionpro.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // ── GET all users — for Chef de Projet dropdown (any authenticated user)
    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(
                userService.getAllUsers().stream()
                        .map(this::toDTO)
                        .collect(Collectors.toList())
        );
    }

    // ── GET only CHEF_PROJET users — for project assignment dropdown
    @GetMapping("/chefs")
    public ResponseEntity<List<UserDTO>> getChefs() {
        return ResponseEntity.ok(
                userService.getUsersByRole(User.Role.CHEF_PROJET).stream()
                        .map(this::toDTO)
                        .collect(Collectors.toList())
        );
    }

    // ── GET one user by ID
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getById(@PathVariable Long id) {
        User user = userService.findById(id);
        return ResponseEntity.ok(toDTO(user));
    }

    // ── POST create account — ADMIN only
    // Admin sets email, password, nom, prenom, role (ADMIN or CHEF_PROJET)
    @PostMapping
    public ResponseEntity<UserDTO> createUser(
            @RequestBody CreateUserRequest req,
            Authentication auth) {

        requireAdmin(auth);

        if (req.getEmail() == null || req.getEmail().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required");
        if (req.getPassword() == null || req.getPassword().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
        if (userService.existsByEmail(req.getEmail().trim()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");

        User.Role role = User.Role.CHEF_PROJET;
        if (req.getRole() != null && !req.getRole().isBlank()) {
            try { role = User.Role.valueOf(req.getRole().toUpperCase().trim()); }
            catch (IllegalArgumentException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Invalid role. Accepted values: ADMIN, CHEF_PROJET, CCB_MANAGER");
            }
        }

        User user = User.builder()
                .email(req.getEmail().trim())
                .password(req.getPassword())
                .nom(req.getNom())
                .prenom(req.getPrenom())
                .role(role)
                .status(User.Status.ACTIVE)
                .build();

        User saved = userService.register(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    // ── PUT update user — ADMIN only (change name, role, status)
    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable Long id,
            @RequestBody CreateUserRequest req,
            Authentication auth) {

        requireAdmin(auth);
        User updated = userService.updateUser(id, req);
        return ResponseEntity.ok(toDTO(updated));
    }

    // ── PUT reset password — ADMIN only
    @PutMapping("/{id}/password")
    public ResponseEntity<String> resetPassword(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, String> body,
            Authentication auth) {

        requireAdmin(auth);
        String newPassword = body.get("password");
        if (newPassword == null || newPassword.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");

        userService.resetPassword(id, newPassword);
        return ResponseEntity.ok("Password updated successfully");
    }

    // ── DELETE user — ADMIN only
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id,
            Authentication auth) {

        requireAdmin(auth);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // ── PRIVATE HELPERS ──────────────────────────────────────────────────────

    private void requireAdmin(Authentication auth) {
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Access restricted to administrators");
    }

    private UserDTO toDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setNom(user.getNom());
        dto.setPrenom(user.getPrenom());
        dto.setNomComplet(buildNomComplet(user));
        dto.setRole(user.getRole() != null ? user.getRole().name() : null);
        dto.setStatus(user.getStatus().name());
        return dto;
    }

    private String buildNomComplet(User user) {
        String nom    = user.getNom()    != null ? user.getNom().trim()    : "";
        String prenom = user.getPrenom() != null ? user.getPrenom().trim() : "";
        String full   = (prenom + " " + nom).trim();
        return full.isEmpty() ? user.getEmail() : full;
    }
}