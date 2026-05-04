package com.clinisys.gestionpro.service;

import com.clinisys.gestionpro.dto.*;
import com.clinisys.gestionpro.dto.request.ProjetRequest;
import com.clinisys.gestionpro.dto.response.ProjetResponse;
import com.clinisys.gestionpro.entity.*;
import com.clinisys.gestionpro.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjetService {

    private final ProjetRepository       projetRepository;
    private final UserRepository         userRepository;
    private final StatutProjetRepository statutRepository;
    private final RegionRepository       regionRepository;

    // ── Get all ───────────────────────────────────────────────────
    public List<ProjetResponse> getAllProjets(String callerEmail, boolean isAdmin) {
        List<Projet> projets = isAdmin
                ? projetRepository.findAllWithDetails()
                : projetRepository.findAllByChefProjetEmail(callerEmail);
        return projets.stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ── Get one ───────────────────────────────────────────────────
    public ProjetResponse getProjetById(Long id, String callerEmail, boolean isAdmin) {
        Projet p = findOrThrow(id);
        if (!isAdmin) {
            if (p.getChefProjet() == null ||
                    !p.getChefProjet().getEmail().equals(callerEmail)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied to this project");
            }
        }
        return toResponse(p);
    }

    // ── Create — admin only ───────────────────────────────────────
    @Transactional
    public ProjetResponse createProjet(ProjetRequest req, boolean isAdmin) {
        if (!isAdmin) throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Seul un administrateur peut créer un projet");
        Projet projet = new Projet();
        applyRequest(projet, req);
        return toResponse(projetRepository.save(projet));
    }

    // ── Update ────────────────────────────────────────────────────
    @Transactional
    public ProjetResponse updateProjet(Long id, ProjetRequest req,
                                       String callerEmail, boolean isAdmin) {
        Projet projet = findOrThrow(id);
        if (!isAdmin) {
            if (projet.getChefProjet() == null ||
                    !projet.getChefProjet().getEmail().equals(callerEmail)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Vous ne pouvez modifier que vos propres projets");
            }
        }
        projet.getLignesFacturation().clear();
        projet.getLignesReglement().clear();
        projetRepository.saveAndFlush(projet);
        applyRequest(projet, req);
        return toResponse(projetRepository.save(projet));
    }

    // ── US-06: Safe delete — admin only ───────────────────────────
    @Transactional
    public void deleteProjet(Long id, boolean isAdmin) {
        if (!isAdmin) throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Seul un administrateur peut supprimer un projet");

        Projet projet = findOrThrow(id);
        checkNoMouvements(projet);
        projetRepository.delete(projet);
    }

    // ── US-06: Movement guard ─────────────────────────────────────
    // Add more checks here as new modules are added (chartes, processus, rapports...)
    private void checkNoMouvements(Projet projet) {
        int factCount = projet.getLignesFacturation().size();
        int reglCount = projet.getLignesReglement().size();

        // TODO Sprint 5+: add charteRepository, processusRepository, rapportRepository checks

        if (factCount > 0 || reglCount > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    String.format(
                            "Ce projet contient %d ligne(s) de facturation et %d ligne(s) de règlement. " +
                                    "Supprimez d'abord ces éléments avant de supprimer le projet.",
                            factCount, reglCount));
        }
    }

    // ── Helpers ───────────────────────────────────────────────────
    private Projet findOrThrow(Long id) {
        return projetRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found avec l'ID : " + id));
    }

    private void applyRequest(Projet projet, ProjetRequest req) {
        projet.setNom(req.getNom());
        projet.setDescription(req.getDescription());
        projet.setBudgetPrevu(req.getBudgetPrevu());
        projet.setDateDebut(req.getDateDebut());
        projet.setDateFinPrevue(req.getDateFinPrevue());

        projet.setChefProjet(req.getChefProjetId() != null
                ? userRepository.findById(req.getChefProjetId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Project manager not found : " + req.getChefProjetId()))
                : null);

        projet.setStatut(req.getStatutId() != null
                ? statutRepository.findById(req.getStatutId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Status not found : " + req.getStatutId()))
                : null);

        projet.setRegion(req.getRegionId() != null
                ? regionRepository.findById(req.getRegionId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Region not found : " + req.getRegionId()))
                : null);

        if (req.getLignesFacturation() != null) {
            req.getLignesFacturation().forEach(dto -> {
                LigneFacturation l = LigneFacturation.builder()
                        .libelle(dto.getLibelle()).dateDebut(dto.getDateDebut())
                        .dateFin(dto.getDateFin()).projet(projet).build();
                projet.getLignesFacturation().add(l);
            });
        }

        if (req.getLignesReglement() != null) {
            req.getLignesReglement().forEach(dto -> {
                LigneReglement l = LigneReglement.builder()
                        .libelle(dto.getLibelle()).dateEcheance(dto.getDateEcheance())
                        .montant(dto.getMontant()).projet(projet).build();
                projet.getLignesReglement().add(l);
            });
        }
    }

    private ProjetResponse toResponse(Projet p) {
        ProjetResponse r = new ProjetResponse();
        r.setId(p.getId()); r.setNom(p.getNom());
        r.setDescription(p.getDescription()); r.setBudgetPrevu(p.getBudgetPrevu());
        r.setDateDebut(p.getDateDebut()); r.setDateFinPrevue(p.getDateFinPrevue());

        if (p.getChefProjet() != null) {
            r.setChefProjetId(p.getChefProjet().getId());
            r.setChefProjetNomComplet(nomComplet(p.getChefProjet()));
        }
        if (p.getStatut() != null) {
            r.setStatutId(p.getStatut().getId());
            r.setStatutCode(p.getStatut().getCode());
            r.setStatutLibelle(p.getStatut().getLibelle());
        }
        if (p.getRegion() != null) {
            r.setRegionId(p.getRegion().getId());
            r.setRegionNom(p.getRegion().getNom());
        }

        r.setLignesFacturation(p.getLignesFacturation().stream().map(l -> {
            LigneFacturationDTO d = new LigneFacturationDTO();
            d.setId(l.getId()); d.setLibelle(l.getLibelle());
            d.setDateDebut(l.getDateDebut()); d.setDateFin(l.getDateFin());
            return d;
        }).collect(Collectors.toList()));

        r.setLignesReglement(p.getLignesReglement().stream().map(l -> {
            LigneReglementDTO d = new LigneReglementDTO();
            d.setId(l.getId()); d.setLibelle(l.getLibelle());
            d.setDateEcheance(l.getDateEcheance()); d.setMontant(l.getMontant());
            return d;
        }).collect(Collectors.toList()));

        return r;
    }

    private String nomComplet(User u) {
        String full = ((u.getPrenom() != null ? u.getPrenom() : "") + " "
                + (u.getNom() != null ? u.getNom() : "")).trim();
        return full.isEmpty() ? u.getEmail() : full;
    }
}