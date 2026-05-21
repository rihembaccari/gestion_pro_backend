package com.clinisys.gestionpro.controller;

import com.clinisys.gestionpro.service.AiTacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI Task Generation endpoints.
 *
 * POST  /api/projets/{id}/ai/generer-taches      → Gemini generates tasks (NOT saved to DB)
 * PATCH /api/projets/{id}/ai/taches/review       → ACCEPT / REFUSE / CHANGE one task
 * POST  /api/projets/{id}/ai/review-all          → Bulk ACCEPT or REFUSE all tasks
 *
 * NOTE: GET /taches-en-attente removed — tasks are no longer pre-saved to DB.
 *       The frontend keeps them in React state after generation.
 */
@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AiTacheController {

    private final AiTacheService aiTacheService;

    // ── 1. Generate AI tasks (returns suggestions, saves NOTHING to DB) ──
    @PostMapping("/api/projets/{projetId}/ai/generer-taches")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF_PROJET')")
    public ResponseEntity<Map<String, Object>> genererTaches(
            @PathVariable Long projetId) {

        Map<String, Object> response = aiTacheService.generateTaches(projetId);
        return ResponseEntity.ok(response);
    }

    // ── 2. Review ONE task — only ACCEPT/CHANGE saves to DB ─────────────
    @PatchMapping("/api/projets/{projetId}/ai/taches/review")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF_PROJET')")
    public ResponseEntity<Map<String, Object>> reviewTache(
            @PathVariable Long projetId,
            @RequestBody Map<String, Object> body) {

        String action = (String) body.get("action");
        return ResponseEntity.ok(aiTacheService.reviewTache(projetId, action, body));
    }

    // ── 3. Bulk: ACCEPT all (saves all to DB) or REFUSE all (discards) ──
    @PostMapping("/api/projets/{projetId}/ai/review-all")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF_PROJET')")
    public ResponseEntity<Map<String, Object>> reviewAll(
            @PathVariable Long projetId,
            @RequestBody Map<String, Object> body) {

        String action = (String) body.get("action");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> tasks =
                (List<Map<String, Object>>) body.get("tasks");

        return ResponseEntity.ok(aiTacheService.reviewAll(projetId, action, tasks));
    }
}