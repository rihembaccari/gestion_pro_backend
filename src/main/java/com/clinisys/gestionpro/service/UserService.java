package com.clinisys.gestionpro.service;

import com.clinisys.gestionpro.dto.request.CreateUserRequest;
import com.clinisys.gestionpro.entity.User;
import com.clinisys.gestionpro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // ── Used by AuthController ────────────────────────────────────────────
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    // Encodes password then saves
    public User register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    // ── Used by UserController ────────────────────────────────────────────

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getUsersByRole(User.Role role) {
        return userRepository.findByRole(role);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found : " + email));
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found : " + id));
    }

    // Admin updates name, role, status — does NOT change password here
    public User updateUser(Long id, CreateUserRequest req) {
        User user = findById(id);
        if (req.getNom()    != null) user.setNom(req.getNom());
        if (req.getPrenom() != null) user.setPrenom(req.getPrenom());
        if (req.getRole()   != null && !req.getRole().isBlank()) {
            try {
                user.setRole(User.Role.valueOf(req.getRole().toUpperCase().trim()));
            } catch (IllegalArgumentException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Invalid role : " + req.getRole());
            }
        }
        return userRepository.save(user);
    }

    // Admin resets a user's password
    public void resetPassword(Long id, String newPassword) {
        User user = findById(id);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // Admin deletes a user
    public void deleteUser(Long id) {
        User user = findById(id);
        userRepository.delete(user);
    }

    // ── Legacy methods kept for compatibility ─────────────────────────────
    public List<User> getPendingUsers() {
        return userRepository.findByStatus(User.Status.PENDING);
    }

    public User assignRole(Long userId, String role) {
        User user = findById(userId);
        user.setRole(User.Role.valueOf(role.toUpperCase()));
        user.setStatus(User.Status.ACTIVE);
        return userRepository.save(user);
    }
}