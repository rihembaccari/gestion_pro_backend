package com.clinisys.gestionpro.controller;

import com.clinisys.gestionpro.dto.request.RisqueRequestDto;
import com.clinisys.gestionpro.dto.response.RisqueDto;
import com.clinisys.gestionpro.service.RisqueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RisqueController {

    private final RisqueService risqueService;

    /** GET /api/projets/{projetId}/risques?statut=&niveau=&respId= */
    @GetMapping("/api/projets/{projetId}/risques")
    public ResponseEntity<List<RisqueDto>> list(
            @PathVariable Long   projetId,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String niveau,
            @RequestParam(required = false) Long   respId) {
        return ResponseEntity.ok(
                risqueService.findByProjet(projetId, statut, niveau, respId));
    }

    /** GET /api/risques/{id} */
    @GetMapping("/api/risques/{id}")
    public ResponseEntity<RisqueDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(risqueService.getById(id));
    }

    /** POST /api/projets/{projetId}/risques */
    @PostMapping("/api/projets/{projetId}/risques")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<RisqueDto> create(
            @PathVariable Long projetId,
            @RequestBody  RisqueRequestDto req) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(risqueService.create(projetId, req));
    }

    /** PUT /api/risques/{id} */
    @PutMapping("/api/risques/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<RisqueDto> update(
            @PathVariable Long id,
            @RequestBody  RisqueRequestDto req) {
        return ResponseEntity.ok(risqueService.update(id, req));
    }

    /** DELETE /api/risques/{id} */
    @DeleteMapping("/api/risques/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        risqueService.delete(id);
        return ResponseEntity.noContent().build();
    }
}