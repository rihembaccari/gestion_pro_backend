package com.clinisys.gestionpro.controller;

import com.clinisys.gestionpro.dto.StatutProjetDTO;
import com.clinisys.gestionpro.entity.StatutProjet;
import com.clinisys.gestionpro.repository.StatutProjetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/statuts")
@RequiredArgsConstructor
public class StatutProjetController {

    private final StatutProjetRepository statutRepository;

    // GET all statuts — populates the dropdown
    @GetMapping
    public ResponseEntity<List<StatutProjetDTO>> getAllStatuts() {
        return ResponseEntity.ok(
                statutRepository.findAllByOrderByOrdreAsc()
                        .stream()
                        .map(s -> new StatutProjetDTO(s.getId(), s.getCode(), s.getLibelle()))
                        .collect(Collectors.toList())
        );
    }

    // POST — admin adds a new statut
    @PostMapping
    public ResponseEntity<StatutProjetDTO> createStatut(@RequestBody StatutProjetDTO dto) {
        StatutProjet s = StatutProjet.builder()
                .code(dto.getCode().toUpperCase())
                .libelle(dto.getLibelle())
                .ordre(0)
                .build();
        StatutProjet saved = statutRepository.save(s);
        return ResponseEntity.status(201)
                .body(new StatutProjetDTO(saved.getId(), saved.getCode(), saved.getLibelle()));
    }

    // DELETE — admin removes a statut
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStatut(@PathVariable Long id) {
        statutRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}