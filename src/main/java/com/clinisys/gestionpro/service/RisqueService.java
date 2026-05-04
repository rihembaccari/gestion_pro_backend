package com.clinisys.gestionpro.service;

import com.clinisys.gestionpro.dto.request.RisqueRequestDto;
import com.clinisys.gestionpro.dto.response.RisqueDto;
import com.clinisys.gestionpro.entity.Risque;
import com.clinisys.gestionpro.entity.enums.*;
import com.clinisys.gestionpro.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RisqueService {

    private final RisqueRepository  risqueRepo;
    private final ProjetRepository  projetRepo;
    private final UserRepository    userRepo;

    // ── READ ────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<RisqueDto> findByProjet(Long projetId,
                                        String statut,
                                        String niveau,
                                        Long   respId) {
        StatutRisque s = statut != null && !statut.isBlank()
                ? StatutRisque.valueOf(statut) : null;
        NiveauRisque n = niveau != null && !niveau.isBlank()
                ? NiveauRisque.valueOf(niveau) : null;

        return risqueRepo.findByFilters(projetId, s, n, respId)
                .stream()
                .map(RisqueDto::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RisqueDto getById(Long id) {
        return RisqueDto.from(findOrThrow(id));
    }

    // ── CREATE ──────────────────────────────────────────────────────
    @Transactional
    public RisqueDto create(Long projetId, RisqueRequestDto req) {
        Risque r = new Risque();
        r.setProjet(projetRepo.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found: " + projetId)));
        applyRequest(r, req);
        r.setNiveauRisque(calculerNiveauRisque(r.getProbabilite(), r.getImpact()));
        if (r.getDateIdentification() == null) r.setDateIdentification(LocalDate.now());
        return RisqueDto.from(risqueRepo.save(r));
    }

    // ── UPDATE ──────────────────────────────────────────────────────
    @Transactional
    public RisqueDto update(Long id, RisqueRequestDto req) {
        Risque r = findOrThrow(id);
        applyRequest(r, req);
        r.setNiveauRisque(calculerNiveauRisque(r.getProbabilite(), r.getImpact()));
        return RisqueDto.from(risqueRepo.save(r));
    }

    // ── DELETE ──────────────────────────────────────────────────────
    @Transactional
    public void delete(Long id) {
        if (!risqueRepo.existsById(id))
            throw new EntityNotFoundException("Risk not found: " + id);
        risqueRepo.deleteById(id);
    }

    // ── BUSINESS LOGIC: Risk Level Matrix ───────────────────────────
    /**
     * Calculates risk level from probability × impact matrix.
     *
     * Matrix:
     *               FAIBLE   MOYEN    ELEVE    CRITIQUE
     * FAIBLE  →     BAS      BAS      MODERE   MODERE
     * MOYENNE →     BAS      MODERE   MODERE   HAUT
     * ELEVEE  →     MODERE   HAUT     HAUT     EXTREME
     */
    public NiveauRisque calculerNiveauRisque(Probabilite prob, Impact impact) {
        if (prob == null || impact == null) return NiveauRisque.BAS;

        return switch (prob) {
            case FAIBLE  -> switch (impact) {
                case FAIBLE, MOYEN -> NiveauRisque.BAS;
                case ELEVE         -> NiveauRisque.MODERE;
                case CRITIQUE      -> NiveauRisque.MODERE;
            };
            case MOYENNE -> switch (impact) {
                case FAIBLE        -> NiveauRisque.BAS;
                case MOYEN         -> NiveauRisque.MODERE;
                case ELEVE         -> NiveauRisque.MODERE;
                case CRITIQUE      -> NiveauRisque.HAUT;
            };
            case ELEVEE  -> switch (impact) {
                case FAIBLE        -> NiveauRisque.MODERE;
                case MOYEN         -> NiveauRisque.HAUT;
                case ELEVE         -> NiveauRisque.HAUT;
                case CRITIQUE      -> NiveauRisque.EXTREME;
            };
        };
    }

    // ── HELPERS ─────────────────────────────────────────────────────
    private void applyRequest(Risque r, RisqueRequestDto req) {
        if (req.getDescription() != null)  r.setDescription(req.getDescription());
        if (req.getProbabilite() != null)  r.setProbabilite(req.getProbabilite());
        if (req.getImpact()      != null)  r.setImpact(req.getImpact());
        if (req.getPlanMitigation()  != null) r.setPlanMitigation(req.getPlanMitigation());
        if (req.getPlanContingence() != null) r.setPlanContingence(req.getPlanContingence());
        if (req.getStatut()          != null) r.setStatut(req.getStatut());
        if (req.getDateIdentification() != null) r.setDateIdentification(req.getDateIdentification());
        r.setResponsable(req.getResponsableId() != null
                ? userRepo.getReferenceById(req.getResponsableId())
                : null);
    }

    private Risque findOrThrow(Long id) {
        return risqueRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Risk not found: " + id));
    }
}