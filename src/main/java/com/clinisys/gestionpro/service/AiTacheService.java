package com.clinisys.gestionpro.service;

import com.clinisys.gestionpro.entity.Projet;
import com.clinisys.gestionpro.entity.Tache;
import com.clinisys.gestionpro.repository.ProjetRepository;
import com.clinisys.gestionpro.repository.TacheRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiTacheService {

    private final ProjetRepository        projetRepo;
    private final TacheRepository         tacheRepo;
    private final TacheIdGeneratorService  idGenerator;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";

    // ── 1. Generate AI tasks — NO DB save, return in memory only ───
    @Transactional(readOnly = true)
    public Map<String, Object> generateTaches(Long projetId) {

        Projet projet = projetRepo.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found: " + projetId));

        // Collect existing task titles to avoid duplicates in the prompt
        List<String> existingTitles = tacheRepo.findByProjetId(projetId)
                .stream()
                .map(Tache::getTitre)
                .toList();

        String prompt = buildPrompt(projet, existingTitles);
        String geminiRaw = callGemini(prompt);
        List<Map<String, String>> geminiTasks = parseGeminiResponse(geminiRaw);

        // Return suggestions in memory — NOT saved to DB
        List<Map<String, Object>> suggestions = new ArrayList<>();
        for (Map<String, String> task : geminiTasks) {
            Map<String, Object> dto = new HashMap<>();
            dto.put("titre",        task.getOrDefault("titre",        "Untitled task"));
            dto.put("description",  task.getOrDefault("description",  ""));
            dto.put("priorite",     task.getOrDefault("priorite",     "Moyenne"));
            dto.put("phaseProjet",  task.getOrDefault("phaseProjet",  ""));
            dto.put("typeTache",    task.getOrDefault("typeTache",    ""));
            dto.put("effortEstime", task.getOrDefault("effortEstime", ""));
            dto.put("moduleErp",    task.getOrDefault("moduleErp",    "GEN"));
            suggestions.add(dto);
        }

        log.info("Generated {} AI task suggestions for project {} — NOT saved to DB",
                suggestions.size(), projetId);

        Map<String, Object> response = new HashMap<>();
        response.put("message",   suggestions.size() + " AI tasks suggested — review before saving");
        response.put("taches",    suggestions);
        response.put("projetNom", projet.getNom());
        return response;
    }

    // ── 2. Admin reviews one task: ACCEPT | REFUSE | CHANGE ─────────
    //    Only ACCEPT and CHANGE save to the database.
    //    REFUSE discards silently — task was never in DB.
    @Transactional
    public Map<String, Object> reviewTache(Long projetId,
                                           String action,
                                           Map<String, Object> taskData) {

        Projet projet = projetRepo.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found: " + projetId));

        switch (action.toUpperCase()) {

            case "ACCEPT", "CHANGE" -> {
                // First time this task touches the database
                Tache tache = new Tache();
                tache.setProjet(projet);
                tache.setIdTacheString(idGenerator.nextId(
                        (String) taskData.getOrDefault("moduleErp", "GEN")));
                tache.setTitre(        (String) taskData.getOrDefault("titre",        ""));
                tache.setDescription(  (String) taskData.getOrDefault("description",  ""));
                tache.setPriorite(     (String) taskData.getOrDefault("priorite",     "Moyenne"));
                tache.setPhaseProjet(  (String) taskData.getOrDefault("phaseProjet",  ""));
                tache.setTypeTache(    (String) taskData.getOrDefault("typeTache",    ""));
                tache.setEffortEstime( (String) taskData.getOrDefault("effortEstime", ""));
                tache.setModuleErp(    (String) taskData.getOrDefault("moduleErp",    ""));
                tache.setStatut("Nouvelle"); // saved directly as a normal task
                tacheRepo.save(tache);
                log.info("✅ Task saved to DB: {} (action={})", tache.getTitre(), action);
            }

            case "REFUSE" -> {
                // Task was never in DB — just discard, nothing to delete
                log.info("❌ Task refused and discarded (never saved): {}",
                        taskData.getOrDefault("titre", "unknown"));
            }

            default -> throw new IllegalArgumentException(
                    "Invalid action: " + action + ". Use ACCEPT, REFUSE, or CHANGE");
        }

        return Map.of("message", "Action completed: " + action);
    }

    // ── 3. Bulk accept/refuse — kept for "Accept All" / "Refuse All"
    //    Since tasks are no longer pre-saved, bulk ACCEPT saves all,
    //    bulk REFUSE just discards the list from the frontend.
    @Transactional
    public Map<String, Object> reviewAll(Long projetId,
                                         String action,
                                         List<Map<String, Object>> tasks) {

        Projet projet = projetRepo.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found: " + projetId));

        if (tasks == null || tasks.isEmpty()) {
            return Map.of("message", "No tasks to process");
        }

        int count = tasks.size();

        if ("ACCEPT".equalsIgnoreCase(action)) {
            for (Map<String, Object> taskData : tasks) {
                Tache tache = new Tache();
                tache.setProjet(projet);
                tache.setIdTacheString(idGenerator.nextId(
                        (String) taskData.getOrDefault("moduleErp", "GEN")));
                tache.setTitre(        (String) taskData.getOrDefault("titre",        ""));
                tache.setDescription(  (String) taskData.getOrDefault("description",  ""));
                tache.setPriorite(     (String) taskData.getOrDefault("priorite",     "Moyenne"));
                tache.setPhaseProjet(  (String) taskData.getOrDefault("phaseProjet",  ""));
                tache.setTypeTache(    (String) taskData.getOrDefault("typeTache",    ""));
                tache.setEffortEstime( (String) taskData.getOrDefault("effortEstime", ""));
                tache.setModuleErp(    (String) taskData.getOrDefault("moduleErp",    ""));
                tache.setStatut("Nouvelle");
                tacheRepo.save(tache);
            }
            log.info("✅ Bulk accepted {} tasks for project {}", count, projetId);
            return Map.of("message", count + " AI tasks accepted and added to project");

        } else if ("REFUSE".equalsIgnoreCase(action)) {
            // Nothing to delete from DB — tasks were never saved
            log.info("❌ Bulk refused {} tasks — discarded without saving", count);
            return Map.of("message", count + " AI tasks refused and discarded");

        } else {
            throw new IllegalArgumentException("Invalid bulk action: use ACCEPT or REFUSE");
        }
    }

    // ── Private helpers ─────────────────────────────────────────────

    private String buildPrompt(Projet projet, List<String> existingTitles) {
        String dateDebut   = projet.getDateDebut()     != null ? projet.getDateDebut().toString()     : "not defined";
        String dateFin     = projet.getDateFinPrevue() != null ? projet.getDateFinPrevue().toString() : "not defined";
        String description = projet.getDescription()   != null ? projet.getDescription()              : "No description";
        String existing    = existingTitles.isEmpty()  ? "None yet" : String.join(", ", existingTitles);

        return """
            You are an expert project manager AI.
            Analyze this project and suggest between 5 and 8 concrete, actionable tasks needed to complete it successfully.

            PROJECT DETAILS:
            - Name: %s
            - Description: %s
            - Start date: %s
            - End date: %s

            ALREADY EXISTING TASKS (do not duplicate these):
            %s

            Respond ONLY with a valid JSON array. No explanation, no markdown, no text before or after.

            Exact format required:
            [
              {
                "titre": "Task title",
                "description": "Clear description of what needs to be done and why",
                "priorite": "Haute|Moyenne|Basse",
                "phaseProjet": "Analysis & Scoping|Configuration & Development|Testing & Validation|Training|Deployment|Post Go-Live Support",
                "typeTache": "Development|Analysis|Documentation|Testing|Configuration|Meeting|Other",
                "effortEstime": "8h",
                "moduleErp": "GEN"
              }
            ]

            Rules:
            - Task titles must be specific and actionable
            - Do not mark everything as high priority
            - Estimated effort must be realistic (between 2h and 40h)
            - Cover the full project lifecycle
            - moduleErp must be a short uppercase code (e.g. GEN, DEV, TEST, DOC)
            """.formatted(projet.getNom(), description, dateDebut, dateFin, existing);
    }

    private String callGemini(String prompt) {
        RestTemplate restTemplate = new RestTemplate();

        Map<String, Object> part    = Map.of("text", prompt);
        Map<String, Object> content = Map.of("parts", List.of(part));

        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("temperature",    0.7);
        generationConfig.put("maxOutputTokens", 8192);
        generationConfig.put("thinkingConfig",  Map.of("thinkingBudget", 0));

        Map<String, Object> body = new HashMap<>();
        body.put("contents",         List.of(content));
        body.put("generationConfig", generationConfig);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        String url = GEMINI_URL + geminiApiKey;

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new RuntimeException("Gemini API error: " + response.getStatusCode());
            }
            return response.getBody();
        } catch (Exception e) {
            log.error("Gemini API call failed", e);
            throw new RuntimeException("Cannot reach Gemini API: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, String>> parseGeminiResponse(String rawResponse) {
        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            String text = root
                    .path("candidates").get(0)
                    .path("content")
                    .path("parts").get(0)
                    .path("text")
                    .asText();

            text = text.replaceAll("```json", "").replaceAll("```", "").trim();
            return objectMapper.readValue(text, List.class);
        } catch (Exception e) {
            log.error("Failed to parse Gemini response: {}", rawResponse);
            throw new RuntimeException("AI returned an unexpected format. Please try again.");
        }
    }
}