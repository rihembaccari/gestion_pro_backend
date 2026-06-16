package com.clinisys.gestionpro.controller;

import com.clinisys.gestionpro.dto.request.ProjetRequest;
import com.clinisys.gestionpro.dto.response.ProjetResponse;
import com.clinisys.gestionpro.service.ProjetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projets")
@RequiredArgsConstructor
public class ProjetController {

    private final ProjetService projetService;

    @GetMapping
    public ResponseEntity<List<ProjetResponse>> getAll(Authentication auth) {
        return ResponseEntity.ok(
                projetService.getAllProjets(auth.getName(), canViewAllProjets(auth)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjetResponse> getById(
            @PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(
                projetService.getProjetById(id, auth.getName(), canViewAllProjets(auth)));
    }

    // ADMIN and CCB_MANAGER both need to see all projects
    // (CCB needs the full list to create/evaluate change requests across projects)
    private boolean canViewAllProjets(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")
                        || a.getAuthority().equals("ROLE_CCB_MANAGER"));
    }

    @PostMapping
    public ResponseEntity<ProjetResponse> create(
            @Valid @RequestBody ProjetRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projetService.createProjet(req, isAdmin(auth)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjetResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ProjetRequest req,
            Authentication auth) {
        return ResponseEntity.ok(
                projetService.updateProjet(id, req, auth.getName(), isAdmin(auth)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id, Authentication auth) {

        // DEBUG — remove after confirming delete works
        System.out.println("=== DELETE /api/projets/" + id + " ===");
        System.out.println("User     : " + auth.getName());
        System.out.println("Authorities: " + auth.getAuthorities());
        System.out.println("isAdmin  : " + isAdmin(auth));

        projetService.deleteProjet(id, isAdmin(auth));
        return ResponseEntity.noContent().build();
    }

    // isAdmin used for write operations (create/update/delete remain admin-only)
    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}