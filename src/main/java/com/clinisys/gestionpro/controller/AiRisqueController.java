package com.clinisys.gestionpro.controller;

import com.clinisys.gestionpro.service.AiRisqueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI Risk Management endpoints.
 *
 * POST  /api/projets/{id}/ai/risques/suggest   → Gemini suggests risks (NOT saved to DB)
 * POST  /api/projets/{id}/ai/risques/analyze   → ML score + Gemini recommendation
 * PATCH /api/ai/risques/review                 → ACCEPT / REFUSE / CHANGE one risk
 * POST  /api/projets/{id}/ai/risques/review-all → Bulk accept or refuse all
 * POST  /api/ai/risques/predict                → Predict level for one risk inline
 */
@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AiRisqueController {

    private final AiRisqueService aiRisqueService;

    // ── 1. Suggest AI risks (returns suggestions, saves NOTHING to DB) ──
    @PostMapping("/api/projets/{projetId}/ai/risques/suggest")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF_PROJET')")
    public ResponseEntity<Map<String, Object>> suggestRisques(
            @PathVariable Long projetId) {
        return ResponseEntity.ok(aiRisqueService.suggestRisques(projetId));
    }

    // ── 2. Analyze all existing project risks ───────────────────────────
    @PostMapping("/api/projets/{projetId}/ai/risques/analyze")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF_PROJET')")
    public ResponseEntity<Map<String, Object>> analyzeRisques(
            @PathVariable Long projetId) {
        return ResponseEntity.ok(aiRisqueService.analyzeRisques(projetId));
    }

    // ── 3. Review ONE suggested risk (ACCEPT/REFUSE/CHANGE) ────────────
    // Body must contain: action, projetId, description, probabilite, impact,
    //                    planMitigation, planContingence, niveauRisque
    @PatchMapping("/api/ai/risques/review")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF_PROJET')")
    public ResponseEntity<Map<String, Object>> reviewRisque(
            @RequestBody Map<String, Object> body) {

        String action = (String) body.get("action");
        return ResponseEntity.ok(aiRisqueService.reviewRisque(action, body));
    }

    // ── 4. Bulk: ACCEPT all (saves to DB) or REFUSE all (discards) ─────
    @PostMapping("/api/projets/{projetId}/ai/risques/review-all")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF_PROJET')")
    public ResponseEntity<Map<String, Object>> reviewAll(
            @PathVariable Long projetId,
            @RequestBody Map<String, Object> body) {

        String action = (String) body.get("action");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> risks =
                (List<Map<String, Object>>) body.get("risks");

        return ResponseEntity.ok(aiRisqueService.reviewAll(projetId, action, risks));
    }

    // ── 5. Predict risk level for one risk (called inline from form) ────
    @PostMapping("/api/ai/risques/predict")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF_PROJET')")
    public ResponseEntity<Map<String, Object>> predict(
            @RequestBody Map<String, String> body) {

        return ResponseEntity.ok(aiRisqueService.predictRiskLevel(
                body.get("probabilite"),
                body.get("impact"),
                body.get("description")
        ));
    }
}