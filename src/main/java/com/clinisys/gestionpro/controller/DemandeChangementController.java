package com.clinisys.gestionpro.controller;

import com.clinisys.gestionpro.dto.request.*;
import com.clinisys.gestionpro.dto.response.DemandeChangementDto;
import com.clinisys.gestionpro.service.DemandeChangementService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DemandeChangementController {

    private final DemandeChangementService service;
    private final ObjectMapper objectMapper =
            new ObjectMapper().registerModule(new JavaTimeModule());

    /** GET /api/projets/{projetId}/changements */
    @GetMapping("/api/projets/{projetId}/changements")
    public ResponseEntity<List<DemandeChangementDto>> list(
            @PathVariable Long projetId,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String urgence,
            @RequestParam(required = false) String moduleErp,
            @RequestParam(required = false) Long   demandeurId) {
        return ResponseEntity.ok(
                service.findByProjet(projetId, statut, urgence, moduleErp, demandeurId));
    }

    /** GET /api/changements/{id} */
    @GetMapping("/api/changements/{id}")
    public ResponseEntity<DemandeChangementDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /** POST /api/projets/{projetId}/changements — multipart */
    @PostMapping(value = "/api/projets/{projetId}/changements",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<DemandeChangementDto> create(
            @PathVariable Long projetId,
            @RequestPart("demande") String demandeJson,
            @RequestPart(value = "fichiers", required = false) List<MultipartFile> fichiers)
            throws Exception {
        DemandeChangementRequestDto req =
                objectMapper.readValue(demandeJson, DemandeChangementRequestDto.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(projetId, req, fichiers));
    }

    /** PUT /api/changements/{id}/evaluation — approve or refuse */
    @PutMapping("/api/changements/{id}/evaluation")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<DemandeChangementDto> evaluer(
            @PathVariable Long id,
            @RequestBody EvaluationRequestDto req) {
        return ResponseEntity.ok(service.evaluer(id, req));
    }

    /** PUT /api/changements/{id}/statut — lifecycle updates */
    @PutMapping("/api/changements/{id}/statut")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<DemandeChangementDto> updateStatut(
            @PathVariable Long id,
            @RequestBody StatutUpdateRequestDto req) {
        return ResponseEntity.ok(service.updateStatut(id, req));
    }

    /** POST /api/changements/{id}/commentaires */
    @PostMapping("/api/changements/{id}/commentaires")
    public ResponseEntity<DemandeChangementDto> addComment(
            @PathVariable Long id,
            @RequestBody CommentaireRequestDto req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addComment(id, req));
    }

    /** DELETE /api/changements/{id} */
    @DeleteMapping("/api/changements/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}