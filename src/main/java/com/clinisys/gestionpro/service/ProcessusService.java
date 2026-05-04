package com.clinisys.gestionpro.service;

import com.clinisys.gestionpro.dto.request.*;
import com.clinisys.gestionpro.dto.response.*;



import com.clinisys.gestionpro.entity.Processus;
import com.clinisys.gestionpro.entity.Projet;
import com.clinisys.gestionpro.entity.Tache;
import com.clinisys.gestionpro.repository.ProcessusRepository;
import com.clinisys.gestionpro.repository.ProjetRepository;
import com.clinisys.gestionpro.repository.TacheRepository;
import com.clinisys.gestionpro.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProcessusService {

    private final ProcessusRepository processusRepo;
    private final ProjetRepository    projetRepo;
    private final UserRepository      userRepo;
    private final TacheRepository     tacheRepo;

    // ── List all processus for a project ──────────────────────────────
    @Transactional(readOnly = true)
    public List<ProcessusDto> findByProjet(Long projetId) {
        return processusRepo.findByProjetIdWithTaches(projetId)
                .stream()
                .map(ProcessusDto::from)
                .toList();
    }

    // ── Create processus with its taches ──────────────────────────────
    @Transactional
    public ProcessusDto create(Long projetId, ProcessusRequestDto req) {
        Projet projet = projetRepo.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Projet not found: " + projetId));

        Processus processus = Processus.builder()
                .nom(req.getNom())
                .projet(projet)
                .build();

        if (req.getTaches() != null) {
            req.getTaches().forEach(td -> processus.addTache(buildTache(td, projet)));
        }

        return ProcessusDto.from(processusRepo.save(processus));
    }

    // ── Update processus name + sync tache collection ─────────────────
    @Transactional
    public ProcessusDto update(Long id, ProcessusRequestDto req) {
        Processus processus = processusRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Processus not found: " + id));

        Projet projet = processus.getProjet();
        processus.setNom(req.getNom());

        Map<Long, Tache> existingById = processus.getTaches().stream()
                .filter(t -> t.getId() != null)
                .collect(Collectors.toMap(Tache::getId, t -> t));

        processus.getTaches().clear();

        if (req.getTaches() != null) {
            for (ProcessusTacheRequestDto td : req.getTaches()) {
                if (td.getId() != null && existingById.containsKey(td.getId())) {
                    Tache existing = existingById.get(td.getId());
                    applyFields(existing, td, projet);
                    processus.addTache(existing);
                } else {
                    processus.addTache(buildTache(td, projet));
                }
            }
        }

        return ProcessusDto.from(processusRepo.save(processus));
    }

    // ── Delete processus — cascades to all taches ─────────────────────
    @Transactional
    public void delete(Long id) {
        Processus processus = processusRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Processus not found: " + id));
        processusRepo.delete(processus);
    }

    // ── Quick statut patch on one tache ───────────────────────────────
    @Transactional

    public void updateTacheStatut(Long tacheId, String statut) {
        if (!tacheRepo.existsById(tacheId))
            throw new EntityNotFoundException("Task not found: " + tacheId);
        tacheRepo.updateStatutDirect(tacheId, statut);
    }

    // ── Private helpers ───────────────────────────────────────────────

    private Tache buildTache(ProcessusTacheRequestDto td, Projet projet) {
        Tache t = new Tache();
        applyFields(t, td, projet);
        return t;
    }

    private void applyFields(Tache t, ProcessusTacheRequestDto td, Projet projet) {
        t.setTitre(td.getNom() != null ? td.getNom() : "");
        t.setDateDebut(td.getDateDebut());
        t.setDateFin(td.getDateFin());
        t.setStatut(td.getStatut() != null ? td.getStatut() : "Planifiée");
        t.setProjet(projet);
        t.setRaciR(td.getRaciRId() != null ? userRepo.getReferenceById(td.getRaciRId()) : null);
        t.setRaciA(td.getRaciAId() != null ? userRepo.getReferenceById(td.getRaciAId()) : null);
        t.setRaciC(td.getRaciCId() != null ? userRepo.getReferenceById(td.getRaciCId()) : null);
        t.setRaciI(td.getRaciIId() != null ? userRepo.getReferenceById(td.getRaciIId()) : null);
    }
}