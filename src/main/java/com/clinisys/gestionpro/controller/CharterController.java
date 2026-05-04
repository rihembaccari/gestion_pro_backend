package com.clinisys.gestionpro.controller;

import com.clinisys.gestionpro.dto.request.CharterRequest;
import com.clinisys.gestionpro.dto.response.CharterResponse;
import com.clinisys.gestionpro.service.CharterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/charters")
@RequiredArgsConstructor
public class CharterController {

    private final CharterService charterService;

    // ── GET /api/charters/projet/{projetId} ───────────────────────────────────
    // Returns the charter for a given project.
    // If no charter exists yet → returns an empty form pre-filled with
    // project data (200 OK, not 404) so the frontend can render the form.
    // Both ADMIN and CHEF_PROJET can read charters.
    @GetMapping("/projet/{projetId}")
    public ResponseEntity<CharterResponse> getByProjet(@PathVariable Long projetId) {
        return ResponseEntity.ok(charterService.getByProjetId(projetId));
    }

    // ── POST /api/charters ────────────────────────────────────────────────────
    // Creates or updates the charter for the given project (upsert).
    // The request body contains the full charter including all collections.
    // Returns the saved charter as a response (with generated IDs).
    // Both ADMIN and CHEF_PROJET can save charters.
    @PostMapping
    public ResponseEntity<CharterResponse> save(
            @Valid @RequestBody CharterRequest request) {

        CharterResponse response = charterService.save(request);

        // Return 201 Created if this was a new charter (id was null before save)
        // Return 200 OK if this was an update
        // We can tell by checking: if the charter existed before, projetId was already linked
        // Simple approach: always return 200 — the frontend doesn't need to distinguish
        return ResponseEntity.ok(response);
    }

    // ── DELETE /api/charters/projet/{projetId} ────────────────────────────────
    // Deletes the charter for a given project.
    // Only ADMIN can delete charters (we check this in SecurityConfig).
    @DeleteMapping("/projet/{projetId}")
    public ResponseEntity<Void> deleteByProjet(
            @PathVariable Long projetId,
            Authentication auth) {

        // Only admin can delete
        if (!isAdmin(auth)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        charterService.deleteByProjetId(projetId);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    // ── Helper ────────────────────────────────────────────────────────────────
    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}