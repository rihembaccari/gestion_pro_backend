package com.clinisys.gestionpro.controller;

import com.clinisys.gestionpro.dto.request.*;
import com.clinisys.gestionpro.dto.response.DemandeChangementDto;
import com.clinisys.gestionpro.service.DemandeChangementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DemandeChangementController {

    private final DemandeChangementService service;

    /**
     * GET all changements across ALL projects — CCB_MANAGER only
     * Used by CCB to see everything without needing a project selector
     */
    @GetMapping("/api/changements")
    @PreAuthorize("hasAnyRole('ADMIN','CCB_MANAGER')")
    public ResponseEntity<List<DemandeChangementDto>> listAll(
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String urgence,
            @RequestParam(required = false) String moduleErp) {
        return ResponseEntity.ok(service.findAll(statut, urgence, moduleErp));
    }

    /**
     * GET changements filtered by project — Chef de Projet / Admin
     */
    @GetMapping("/api/projets/{projetId}/changements")
    public ResponseEntity<List<DemandeChangementDto>> listByProjet(
            @PathVariable Long projetId,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String urgence,
            @RequestParam(required = false) String moduleErp,
            @RequestParam(required = false) Long   demandeurId) {
        return ResponseEntity.ok(
                service.findByProjet(projetId, statut, urgence, moduleErp, demandeurId));
    }



    /** GET detail with comments */
    @GetMapping("/api/changements/{id}")
    public ResponseEntity<DemandeChangementDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /** POST create — all authenticated users except none  */
    @PostMapping("/api/projets/{projetId}/changements")
    public ResponseEntity<DemandeChangementDto> create(
            @PathVariable Long projetId,
            @RequestBody DemandeChangementRequestDto req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(projetId, req, null));
    }

    /** PUT evaluation — CCB_MANAGER and ADMIN only */
    @PutMapping("/api/changements/{id}/evaluation")
    @PreAuthorize("hasAnyRole('ADMIN','CCB_MANAGER')")
    public ResponseEntity<DemandeChangementDto> evaluer(
            @PathVariable Long id,
            @RequestBody EvaluationRequestDto req) {
        return ResponseEntity.ok(service.evaluer(id, req));
    }

    /** PUT statut — post-approval lifecycle */
    @PutMapping("/api/changements/{id}/statut")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET','CCB_MANAGER')")
    public ResponseEntity<DemandeChangementDto> updateStatut(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        StatutUpdateRequestDto req = new StatutUpdateRequestDto();
        req.setStatut(com.clinisys.gestionpro.entity.enums.StatutChangement
                .valueOf(body.get("statut")));
        Long auteurId = body.containsKey("auteurId") ?
                Long.parseLong(body.get("auteurId")) : null;
        return ResponseEntity.ok(
                service.updateStatut(id, req, auteurId, body.get("commentaire")));
    }

    /** PUT planification — Chef de Projet and Admin */
    @PutMapping("/api/changements/{id}/planification")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<DemandeChangementDto> updatePlanning(
            @PathVariable Long id,
            @RequestBody EvaluationRequestDto req) {
        return ResponseEntity.ok(service.updatePlanning(id, req));
    }

    /** POST commentaires — all roles */
    @PostMapping("/api/changements/{id}/commentaires")
    public ResponseEntity<DemandeChangementDto> addComment(
            @PathVariable Long id,
            @RequestBody CommentaireRequestDto req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addComment(id, req));
    }

    /** DELETE — ADMIN only */
    @DeleteMapping("/api/changements/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}