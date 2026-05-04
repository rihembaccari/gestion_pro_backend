package com.clinisys.gestionpro.service;

import com.clinisys.gestionpro.dto.request.*;
import com.clinisys.gestionpro.dto.response.*;
import com.clinisys.gestionpro.entity.*;
import com.clinisys.gestionpro.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CharterService {

    private final ProjectCharterRepository charterRepo;
    private final ProjetRepository         projetRepo;

    // ── GET charter for a project ─────────────────────────────────────────────
    // Step 1: load charter + projet info (no collections)
    // Step 2: load each collection separately to avoid MultipleBagFetchException
    // If no charter exists yet → return empty form pre-filled with project data
    public CharterResponse getByProjetId(Long projetId) {
        Projet projet = findProjetOrThrow(projetId);

        Optional<ProjectCharter> optional = charterRepo.findWithDetailsByProjetId(projetId);

        if (optional.isEmpty()) {
            return emptyResponse(projet);
        }

        ProjectCharter charter = optional.get();
        Long charterId = charter.getId();

        // Load each collection in its own separate query
        // One JOIN FETCH per query = no MultipleBagFetchException
        charterRepo.findWithMilestones(charterId)
                .ifPresent(c -> charter.getMilestones().addAll(c.getMilestones()));

        charterRepo.findWithTeamMembers(charterId)
                .ifPresent(c -> charter.getTeamMembers().addAll(c.getTeamMembers()));

        charterRepo.findWithCostLines(charterId)
                .ifPresent(c -> charter.getCostLines().addAll(c.getCostLines()));

        return toResponse(charter, projet);
    }

    // ── CREATE or UPDATE charter (upsert) ─────────────────────────────────────
    // If no charter exists for this project → create new
    // If charter already exists → update in place
    // Frontend always calls POST /api/charters regardless
    @Transactional
    public CharterResponse save(CharterRequest req) {
        Projet projet = findProjetOrThrow(req.projetId());

        // Load existing charter or build a fresh one
        ProjectCharter charter = charterRepo.findByProjetId(req.projetId())
                .orElseGet(() -> {
                    ProjectCharter c = new ProjectCharter();
                    c.setProjet(projet);
                    return c;
                });

        // ── Map scalar fields ────────────────────────────────────────────────
        charter.setProjectSponsor(req.projectSponsor());
        charter.setWithinScope(req.withinScope());
        charter.setOutsideScope(req.outsideScope());
        charter.setSpecialNeeds(req.specialNeeds());
        charter.setRisks(req.risks());
        charter.setConstraints(req.constraints());
        charter.setAssumptions(req.assumptions());

        // ── Replace collections ───────────────────────────────────────────────
        // Clear old rows (orphanRemoval=true deletes them from DB)
        // then add all new rows — JPA + CascadeType.ALL handles the INSERTs

        charter.getMilestones().clear();
        if (req.milestones() != null) {
            req.milestones().forEach(m -> {
                Milestone milestone = new Milestone();
                milestone.setDescription(m.description());
                milestone.setDateDebut(m.dateDebut());
                milestone.setDateFin(m.dateFin());
                charter.addMilestone(milestone); // sets milestone.charter = this
            });
        }

        charter.getTeamMembers().clear();
        if (req.teamMembers() != null) {
            req.teamMembers().forEach(t -> {
                ProjectTeamMember member = new ProjectTeamMember();
                member.setName(t.name());
                member.setRoleResponsibility(t.roleResponsibility());
                member.setDescription(t.description());
                charter.addTeamMember(member);
            });
        }

        charter.getCostLines().clear();
        if (req.costLines() != null) {
            req.costLines().forEach(c -> {
                CostLine costLine = new CostLine();
                costLine.setCostType(c.costType());
                costLine.setVendorLaborName(c.vendorLaborName());
                costLine.setRate(c.rate());
                costLine.setQty(c.qty());
                costLine.recalculate(); // server-side: amount = rate * qty
                charter.addCostLine(costLine);
            });
        }

        // Save charter — CascadeType.ALL saves all children in same transaction
        ProjectCharter saved = charterRepo.save(charter);

        return toResponse(saved, projet);
    }

    // ── DELETE charter ────────────────────────────────────────────────────────
    // Deletes charter + all children (cascade)
    @Transactional
    public void deleteByProjetId(Long projetId) {
        ProjectCharter charter = charterRepo.findByProjetId(projetId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Aucune charte trouvée pour ce projet"));
        charterRepo.delete(charter);
    }

    // ── Mapper: Entity → Response DTO ────────────────────────────────────────
    // Reads the project's read-only fields (name, dates, manager)
    // and maps all collections to their response records
    private CharterResponse toResponse(ProjectCharter c, Projet projet) {

        // Total costs = sum of all costLine amounts
        BigDecimal totalCosts = c.getCostLines().stream()
                .map(cl -> cl.getAmount() != null ? cl.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CharterResponse(
                c.getId(),
                projet.getId(),

                // Read-only project fields — from Projet entity, not stored in charter
                projet.getNom(),
                projet.getDateDebut(),
                projet.getDateFinPrevue(),
                projet.getChefProjet() != null
                        ? projet.getChefProjet().getPrenom() + " " + projet.getChefProjet().getNom()
                        : null,

                // Editable charter fields
                c.getProjectSponsor(),
                c.getWithinScope(),
                c.getOutsideScope(),
                c.getSpecialNeeds(),
                c.getRisks(),
                c.getConstraints(),
                c.getAssumptions(),

                // Collections mapped to response records
                c.getMilestones().stream().map(m ->
                        new MilestoneResponse(
                                m.getId(),
                                m.getDescription(),
                                m.getDateDebut(),
                                m.getDateFin())
                ).toList(),

                c.getTeamMembers().stream().map(t ->
                        new TeamMemberResponse(
                                t.getId(),
                                t.getName(),
                                t.getRoleResponsibility(),
                                t.getDescription())
                ).toList(),

                c.getCostLines().stream().map(cl ->
                        new CostLineResponse(
                                cl.getId(),
                                cl.getCostType(),
                                cl.getVendorLaborName(),
                                cl.getRate(),
                                cl.getQty(),
                                cl.getAmount())
                ).toList(),

                totalCosts
        );
    }

    // ── Empty response: charter doesn't exist yet ─────────────────────────────
    // Returns blank form pre-filled with project info
    // id = null signals to the frontend that this is a new charter
    private CharterResponse emptyResponse(Projet projet) {
        return new CharterResponse(
                null,
                projet.getId(),
                projet.getNom(),
                projet.getDateDebut(),
                projet.getDateFinPrevue(),
                projet.getChefProjet() != null
                        ? projet.getChefProjet().getPrenom() + " " + projet.getChefProjet().getNom()
                        : null,
                null, null, null, null, null, null, null,
                List.of(), List.of(), List.of(),
                BigDecimal.ZERO
        );
    }

    // ── Helper ────────────────────────────────────────────────────────────────
    private Projet findProjetOrThrow(Long projetId) {
        return projetRepo.findById(projetId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found : " + projetId));
    }
}