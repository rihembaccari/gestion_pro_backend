package com.clinisys.gestionpro.service;

import com.clinisys.gestionpro.entity.Projet;
import com.clinisys.gestionpro.entity.Risque;
import com.clinisys.gestionpro.entity.enums.*;
import com.clinisys.gestionpro.repository.ProjetRepository;
import com.clinisys.gestionpro.repository.RisqueRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiRisqueService {

    private final ProjetRepository projetRepo;
    private final RisqueRepository risqueRepo;
    private final RisqueService    risqueService;

    @Value("${ai.risk.service.url:http://localhost:8000}")
    private String aiServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    // ── 1. Suggest risks (Gemini → ML scoring) ─────────────────────
    // Tasks are NOT saved to DB — returned in memory for admin review
    @Transactional(readOnly = true)
    public Map<String, Object> suggestRisques(Long projetId) {

        Projet projet = projetRepo.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found: " + projetId));

        // Collect existing risk descriptions to avoid duplicates
        List<String> existing = risqueRepo
                .findByFilters(projetId, null, null, null)
                .stream()
                .map(Risque::getDescription)
                .toList();

        Map<String, Object> reqBody = new HashMap<>();
        reqBody.put("projetNom",         projet.getNom());
        reqBody.put("projetDescription", projet.getDescription() != null ? projet.getDescription() : "");
        reqBody.put("dateDebut",         projet.getDateDebut()      != null ? projet.getDateDebut().toString()      : null);
        reqBody.put("dateFin",           projet.getDateFinPrevue()  != null ? projet.getDateFinPrevue().toString()  : null);
        reqBody.put("existingRisques",   existing);

        try {
            ResponseEntity<Map> res = restTemplate.postForEntity(
                    aiServiceUrl + "/suggest",
                    new HttpEntity<>(reqBody, jsonHeaders()),
                    Map.class
            );
            if (!res.getStatusCode().is2xxSuccessful() || res.getBody() == null)
                throw new RuntimeException("FastAPI /suggest returned: " + res.getStatusCode());

            log.info("✅ Gemini suggested {} risks for project {}",
                    res.getBody().get("count"), projetId);
            return res.getBody();

        } catch (Exception e) {
            log.error("AI suggest failed", e);
            throw new RuntimeException(
                    "AI service unavailable. Make sure FastAPI is running on port 8000.\n" + e.getMessage());
        }
    }

    // ── 2. Admin reviews one suggested risk ─────────────────────────
    // ACCEPT / CHANGE → saves to DB as OUVERT
    // REFUSE          → discards silently, nothing saved
    @Transactional
    public Map<String, Object> reviewRisque(String action, Map<String, Object> body) {

        Long projetId = Long.valueOf(body.get("projetId").toString());

        Projet projet = projetRepo.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found: " + projetId));

        switch (action.toUpperCase()) {

            case "ACCEPT", "CHANGE" -> {
                Risque r = new Risque();
                r.setProjet(projet);
                r.setDescription((String) body.getOrDefault("description", ""));
                r.setProbabilite(Probabilite.valueOf((String) body.getOrDefault("probabilite", "MOYENNE")));
                r.setImpact(Impact.valueOf((String) body.getOrDefault("impact", "MOYEN")));
                r.setPlanMitigation((String) body.getOrDefault("planMitigation", ""));
                r.setPlanContingence((String) body.getOrDefault("planContingence", ""));
                r.setDateIdentification(LocalDate.now());
                r.setStatut(StatutRisque.OUVERT);
                // Recalculate niveau with Java matrix (reliable fallback)
                r.setNiveauRisque(risqueService.calculerNiveauRisque(r.getProbabilite(), r.getImpact()));
                // If ML provided a level, override
                if (body.containsKey("niveauRisque")) {
                    try {
                        r.setNiveauRisque(NiveauRisque.valueOf((String) body.get("niveauRisque")));
                    } catch (Exception ignored) {}
                }
                risqueRepo.save(r);
                log.info("✅ Risk saved to DB: {} (action={})", r.getDescription(), action);

                // Send feedback to ML model
                sendFeedback(
                        (String) body.getOrDefault("probabilite", "MOYENNE"),
                        (String) body.getOrDefault("impact", "MOYEN"),
                        (String) body.getOrDefault("niveauRisque", r.getNiveauRisque().name()),
                        r.getNiveauRisque().name(),
                        action,
                        projetId
                );
            }

            case "REFUSE" -> {
                log.info("❌ Risk refused and discarded (never saved)");
                // Send negative feedback to ML
                sendFeedback(
                        (String) body.getOrDefault("probabilite", "MOYENNE"),
                        (String) body.getOrDefault("impact", "MOYEN"),
                        (String) body.getOrDefault("niveauRisque", "MODERE"),
                        (String) body.getOrDefault("niveauRisque", "MODERE"),
                        "REFUSE",
                        projetId
                );
            }

            default -> throw new IllegalArgumentException("Invalid action: " + action + ". Use ACCEPT, REFUSE, or CHANGE");
        }

        return Map.of("message", "Action completed: " + action);
    }

    // ── 3. Bulk review: ACCEPT all saves all, REFUSE all discards all
    @Transactional
    public Map<String, Object> reviewAll(Long projetId, String action,
                                         List<Map<String, Object>> risks) {

        Projet projet = projetRepo.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found: " + projetId));

        if (risks == null || risks.isEmpty())
            return Map.of("message", "No risks to process");

        int count = risks.size();

        if ("ACCEPT".equalsIgnoreCase(action)) {
            for (Map<String, Object> risk : risks) {
                try {
                    Risque r = new Risque();
                    r.setProjet(projet);
                    r.setDescription((String) risk.getOrDefault("description", ""));
                    r.setProbabilite(Probabilite.valueOf((String) risk.getOrDefault("probabilite", "MOYENNE")));
                    r.setImpact(Impact.valueOf((String) risk.getOrDefault("impact", "MOYEN")));
                    r.setPlanMitigation((String) risk.getOrDefault("planMitigation", ""));
                    r.setPlanContingence((String) risk.getOrDefault("planContingence", ""));
                    r.setDateIdentification(LocalDate.now());
                    r.setStatut(StatutRisque.OUVERT);
                    r.setNiveauRisque(risqueService.calculerNiveauRisque(r.getProbabilite(), r.getImpact()));
                    if (risk.containsKey("niveauRisque")) {
                        try { r.setNiveauRisque(NiveauRisque.valueOf((String) risk.get("niveauRisque"))); }
                        catch (Exception ignored) {}
                    }
                    risqueRepo.save(r);
                } catch (Exception e) {
                    log.warn("Skipping malformed risk: {}", e.getMessage());
                }
            }
            log.info("✅ Bulk accepted {} risks for project {}", count, projetId);
            return Map.of("message", count + " AI risks accepted and added to project");

        } else if ("REFUSE".equalsIgnoreCase(action)) {
            log.info("❌ Bulk refused {} risks — discarded without saving", count);
            return Map.of("message", count + " AI risks refused and discarded");

        } else {
            throw new IllegalArgumentException("Invalid bulk action: use ACCEPT or REFUSE");
        }
    }

    // ── 4. Analyze all project risks (ML score + Gemini narrative) ──
    public Map<String, Object> analyzeRisques(Long projetId) {

        Projet projet = projetRepo.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found: " + projetId));

        List<Risque> risques = risqueRepo.findByFilters(projetId, null, null, null)
                .stream()
                .filter(r -> r.getStatut() != StatutRisque.AI_PENDING)
                .toList();

        List<Map<String, Object>> risqueData = risques.stream().map(r -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id",          r.getId());
            m.put("description", r.getDescription());
            m.put("niveauRisque",r.getNiveauRisque().name());
            m.put("probabilite", r.getProbabilite().name());
            m.put("impact",      r.getImpact().name());
            m.put("statut",      r.getStatut().name());
            return m;
        }).toList();

        try {
            ResponseEntity<Map> res = restTemplate.postForEntity(
                    aiServiceUrl + "/analyze",
                    new HttpEntity<>(
                            Map.of("projetNom", projet.getNom(), "risques", risqueData),
                            jsonHeaders()
                    ),
                    Map.class
            );
            if (res.getStatusCode().is2xxSuccessful() && res.getBody() != null)
                return res.getBody();
            throw new RuntimeException("FastAPI /analyze error");
        } catch (Exception e) {
            log.error("AI analyze failed — returning basic stats", e);
            return Map.of(
                    "totalRisks",    risques.size(),
                    "globalScore",   0.0,
                    "recommendation","AI service unavailable",
                    "fallback",      true
            );
        }
    }

    // ── 5. Predict risk level for a single risk ─────────────────────
    public Map<String, Object> predictRiskLevel(String probabilite, String impact,
                                                String description) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("probabilite",  probabilite);
            body.put("impact",       impact);
            body.put("description",  description);

            ResponseEntity<Map> res = restTemplate.postForEntity(
                    aiServiceUrl + "/predict",
                    new HttpEntity<>(body, jsonHeaders()),
                    Map.class
            );
            if (res.getStatusCode().is2xxSuccessful() && res.getBody() != null)
                return res.getBody();
            throw new RuntimeException("FastAPI /predict error");

        } catch (Exception e) {
            log.warn("AI predict failed — using matrix fallback: {}", e.getMessage());
            NiveauRisque niveau = risqueService.calculerNiveauRisque(
                    Probabilite.valueOf(probabilite), Impact.valueOf(impact));
            return Map.of(
                    "niveauRisque", niveau.name(),
                    "confidence",   1.0,
                    "fallback",     true
            );
        }
    }

    // ── Feedback to ML (non-blocking, failure is not critical) ──────
    private void sendFeedback(String probabilite, String impact,
                              String niveauPredicted, String niveauActual,
                              String action, Long projetId) {
        try {
            Map<String, Object> feedback = new HashMap<>();
            feedback.put("probabilite",          probabilite);
            feedback.put("impact",               impact);
            feedback.put("niveauPredicted",      niveauPredicted);
            feedback.put("niveauActual",         niveauActual);
            feedback.put("action",               action);
            feedback.put("projectRiskScore",     computeProjectRiskScore(projetId));
            feedback.put("historicalAcceptRate", computeAcceptRate(projetId));

            restTemplate.postForEntity(
                    aiServiceUrl + "/feedback",
                    new HttpEntity<>(feedback, jsonHeaders()),
                    Map.class
            );
            log.info("📊 Feedback sent to ML: action={} niveau={}", action, niveauActual);
        } catch (Exception e) {
            log.warn("Feedback send failed (non-critical): {}", e.getMessage());
        }
    }

    private double computeProjectRiskScore(Long projetId) {
        try {
            List<Risque> all = risqueRepo.findByFilters(projetId, null, null, null);
            if (all.isEmpty()) return 0.5;
            Map<String, Integer> w = Map.of("BAS",1,"MODERE",3,"HAUT",6,"EXTREME",10);
            double score = all.stream()
                    .mapToInt(r -> w.getOrDefault(r.getNiveauRisque().name(), 1))
                    .average().orElse(5.0);
            return Math.min(score / 10.0, 1.0);
        } catch (Exception e) { return 0.5; }
    }

    private double computeAcceptRate(Long projetId) {
        try {
            List<Risque> all = risqueRepo.findByFilters(projetId, null, null, null);
            if (all.isEmpty()) return 0.5;
            long open = all.stream()
                    .filter(r -> r.getStatut() == StatutRisque.OUVERT
                            || r.getStatut() == StatutRisque.EN_SUIVI)
                    .count();
            return (double) open / all.size();
        } catch (Exception e) { return 0.5; }
    }

    private HttpHeaders jsonHeaders() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }
}