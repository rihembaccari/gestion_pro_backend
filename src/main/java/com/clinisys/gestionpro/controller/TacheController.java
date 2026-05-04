package com.clinisys.gestionpro.controller;

import com.clinisys.gestionpro.dto.request.TacheRequestDto;
import com.clinisys.gestionpro.dto.response.TacheDto;
import com.clinisys.gestionpro.service.TacheService;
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
public class TacheController {

    private final TacheService tacheService;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    /**
     * GET /api/projets/{projetId}/taches
     * Optional query params: statut, assigneAId, priorite
     */
    @GetMapping("/api/projets/{projetId}/taches")
    public ResponseEntity<List<TacheDto>> listByProjet(
            @PathVariable Long projetId,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) Long assigneAId,
            @RequestParam(required = false) String priorite) {
        return ResponseEntity.ok(tacheService.findByProjet(projetId, statut, assigneAId, priorite));
    }

    /**
     * GET /api/taches/{id}
     */
    @GetMapping("/api/taches/{id}")
    public ResponseEntity<TacheDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tacheService.getById(id));
    }

    /**
     * POST /api/projets/{projetId}/taches
     * multipart/form-data: part "tache" = JSON, part "fichiers" = file(s)
     */
    @PostMapping(value = "/api/projets/{projetId}/taches",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<TacheDto> create(
            @PathVariable Long projetId,
            @RequestPart("tache") String tacheJson,
            @RequestPart(value = "fichiers", required = false) List<MultipartFile> fichiers)
            throws Exception {
        TacheRequestDto req = objectMapper.readValue(tacheJson, TacheRequestDto.class);
        TacheDto created = tacheService.create(projetId, req, fichiers);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT /api/taches/{id}
     * multipart/form-data: part "tache" = JSON, part "fichiers" = new file(s)
     */
    @PutMapping(value = "/api/taches/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<TacheDto> update(
            @PathVariable Long id,
            @RequestPart("tache") String tacheJson,
            @RequestPart(value = "fichiers", required = false) List<MultipartFile> fichiers)
            throws Exception {
        TacheRequestDto req = objectMapper.readValue(tacheJson, TacheRequestDto.class);
        return ResponseEntity.ok(tacheService.update(id, req, fichiers));
    }

    /**
     * DELETE /api/taches/{id}
     * Returns 409 if this tache is a prerequisite for another.
     */
    @DeleteMapping("/api/taches/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tacheService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * DELETE /api/taches/{tacheId}/fichiers/{fichierId}
     */
    @DeleteMapping("/api/taches/{tacheId}/fichiers/{fichierId}")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_PROJET')")
    public ResponseEntity<Void> deleteFichier(
            @PathVariable Long tacheId,
            @PathVariable Long fichierId) {
        tacheService.deleteFichier(tacheId, fichierId);
        return ResponseEntity.noContent().build();
    }
}