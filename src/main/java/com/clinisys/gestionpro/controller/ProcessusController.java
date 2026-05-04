package com.clinisys.gestionpro.controller;

import com.clinisys.gestionpro.dto.request.*;
import com.clinisys.gestionpro.dto.response.*;
import com.clinisys.gestionpro.service.ProcessusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProcessusController {

    private final ProcessusService processusService;

    /** GET /api/projets/{projetId}/processus */
    @GetMapping("/api/projets/{projetId}/processus")
    public ResponseEntity<List<ProcessusDto>> getByProjet(@PathVariable Long projetId) {
        return ResponseEntity.ok(processusService.findByProjet(projetId));
    }

    /** POST /api/projets/{projetId}/processus */
    @PostMapping("/api/projets/{projetId}/processus")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<ProcessusDto> create(
            @PathVariable Long projetId,
            @RequestBody ProcessusRequestDto req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(processusService.create(projetId, req));
    }

    /** PUT /api/processus/{id} */
    @PutMapping("/api/processus/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<ProcessusDto> update(
            @PathVariable Long id,
            @RequestBody ProcessusRequestDto req) {
        return ResponseEntity.ok(processusService.update(id, req));
    }

    /** DELETE /api/processus/{id} */
    @DeleteMapping("/api/processus/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        processusService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * PATCH /api/taches/{id}/statut
     * Updates only the statut field using a direct SQL query.
     * Uses updateStatutDirect() to avoid the "nom NOT NULL" DB constraint
     * that would be violated if we did a full entity save().
     */
    @PatchMapping("/api/taches/{id}/statut")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<Void> patchStatut(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        processusService.updateTacheStatut(id, body.get("statut"));
        return ResponseEntity.noContent().build();
    }
}