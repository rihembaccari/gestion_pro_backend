package com.clinisys.gestionpro.service;

import com.clinisys.gestionpro.dto.request.*;
import com.clinisys.gestionpro.dto.response.DemandeChangementDto;
import com.clinisys.gestionpro.entity.*;
import com.clinisys.gestionpro.entity.enums.StatutChangement;
import com.clinisys.gestionpro.entity.enums.Urgence;
import com.clinisys.gestionpro.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DemandeChangementService {

    private final DemandeChangementRepository    demandeRepo;
    private final CommentaireChangementRepository commentaireRepo;
    private final ProjetRepository               projetRepo;
    private final UserRepository                 userRepo;
    private final ChangeRequestIdGeneratorService idGenerator;

    private static final Map<StatutChangement, Set<StatutChangement>> TRANSITIONS =
            Map.of(
                    StatutChangement.EN_ATTENTE, Set.of(StatutChangement.EN_ANALYSE),
                    StatutChangement.EN_ANALYSE, Set.of(StatutChangement.APPROUVEE,
                            StatutChangement.REFUSEE),
                    StatutChangement.APPROUVEE,  Set.of(StatutChangement.EN_COURS),
                    StatutChangement.EN_COURS,   Set.of(StatutChangement.LIVREE),
                    StatutChangement.LIVREE,     Set.of(StatutChangement.FERMEE),
                    StatutChangement.REFUSEE,    Set.of(),
                    StatutChangement.FERMEE,     Set.of()
            );

    // ── Filtered by project (Chef de Projet / Admin) ─────────
    @Transactional(readOnly = true)
    public List<DemandeChangementDto> findByProjet(Long projetId, String statut,
                                                   String urgence, String moduleErp,
                                                   Long demandeurId) {
        StatutChangement s = parse(statut,  StatutChangement.class);
        Urgence          u = parse(urgence, Urgence.class);
        String mod = (moduleErp != null && moduleErp.isBlank()) ? null : moduleErp;
        return demandeRepo.findByFilters(projetId, s, u, mod, demandeurId)
                .stream().map(DemandeChangementDto::from).collect(Collectors.toList());
    }

    // ── All changements — CCB/ADMIN sees all projects ────
    @Transactional(readOnly = true)
    public List<DemandeChangementDto> findAll(String statut, String urgence, String moduleErp) {
        StatutChangement s = parse(statut,  StatutChangement.class);
        Urgence          u = parse(urgence, Urgence.class);
        String mod = (moduleErp != null && moduleErp.isBlank()) ? null : moduleErp;
        return demandeRepo.findAllWithFilters(s, u, mod)
                .stream().map(DemandeChangementDto::from).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DemandeChangementDto getById(Long id) {
        return DemandeChangementDto.from(findOrThrow(id));
    }

    @Transactional
    public DemandeChangementDto create(Long projetId,
                                       DemandeChangementRequestDto req,
                                       List<MultipartFile> files) {
        Projet projet = projetRepo.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found: " + projetId));
        if (req.getTitre() == null || req.getTitre().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Titre is required");

        DemandeChangement d = DemandeChangement.builder()
                .projet(projet)
                .idChangementString(idGenerator.nextId())
                .titre(req.getTitre())
                .description(req.getDescription())
                .justificationMetier(req.getJustificationMetier())
                .impactEstime(req.getImpactEstime())
                .typeChangement(req.getTypeChangement())
                .urgence(req.getUrgence())
                .impactChangement(req.getImpactChangement())
                .moduleErp(req.getModuleErp())
                .effortEstime(req.getEffortEstime())
                .dateLivraisonPrevue(req.getDateLivraisonPrevue())
                .statut(StatutChangement.EN_ATTENTE)
                .dateSoumission(LocalDateTime.now())
                .build();

        if (req.getDemandeurId() != null)
            d.setDemandeur(userRepo.getReferenceById(req.getDemandeurId()));
        if (req.getChefProjetAssigneId() != null)
            d.setChefProjetAssigne(userRepo.getReferenceById(req.getChefProjetAssigneId()));

        return DemandeChangementDto.from(demandeRepo.save(d));
    }

    @Transactional
    public DemandeChangementDto evaluer(Long id, EvaluationRequestDto req) {
        DemandeChangement d = findOrThrow(id);
        validateTransition(d.getStatut(), req.getStatut());

        if (req.getStatut() == StatutChangement.REFUSEE &&
                (req.getCommentaire() == null || req.getCommentaire().isBlank()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Un commentaire est obligatoire en cas de refus");

        d.setStatut(req.getStatut());
        d.setDateApprobation(LocalDateTime.now());

        if (req.getStatut() == StatutChangement.APPROUVEE) {
            d.setEffortEstime(req.getEffortEstime());
            d.setDateLivraisonPrevue(req.getDateLivraisonPrevue());
        }

        if (req.getCommentaire() != null && !req.getCommentaire().isBlank())
            addCommentInternal(d, req.getCommentaire(), req.getApprobateurId());

        return DemandeChangementDto.from(demandeRepo.save(d));
    }

    @Transactional
    public DemandeChangementDto updateStatut(Long id, StatutUpdateRequestDto req,
                                             Long auteurId, String commentaire) {
        DemandeChangement d = findOrThrow(id);
        validateTransition(d.getStatut(), req.getStatut());
        d.setStatut(req.getStatut());
        if (req.getStatut() == StatutChangement.FERMEE)
            d.setDateCloture(LocalDateTime.now());
        String msg = (commentaire != null && !commentaire.isBlank())
                ? commentaire : "Statut changé à : " + req.getStatut().name();
        addCommentInternal(d, msg, auteurId);
        return DemandeChangementDto.from(demandeRepo.save(d));
    }

    @Transactional
    public DemandeChangementDto addComment(Long id, CommentaireRequestDto req) {
        DemandeChangement d = findOrThrow(id);
        if (d.getStatut() == StatutChangement.FERMEE)
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot comment on a closed change request");
        if (req.getContenu() == null || req.getContenu().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Comment content is required");
        addCommentInternal(d, req.getContenu(), req.getAuteurId());
        return DemandeChangementDto.from(demandeRepo.save(d));
    }

    @Transactional
    public DemandeChangementDto updatePlanning(Long id, EvaluationRequestDto req) {
        DemandeChangement d = findOrThrow(id);
        if (d.getStatut() != StatutChangement.APPROUVEE &&
                d.getStatut() != StatutChangement.EN_COURS)
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Planning can only be updated for APPROUVEE or EN_COURS requests");
        d.setEffortEstime(req.getEffortEstime());
        d.setDateLivraisonPrevue(req.getDateLivraisonPrevue());
        return DemandeChangementDto.from(demandeRepo.save(d));
    }

    @Transactional
    public void delete(Long id) {
        DemandeChangement d = findOrThrow(id);
        if (d.getStatut() == StatutChangement.FERMEE)
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete a closed change request");
        demandeRepo.delete(d);
    }

    private void validateTransition(StatutChangement from, StatutChangement to) {
        Set<StatutChangement> allowed = TRANSITIONS.getOrDefault(from, Set.of());
        if (!allowed.contains(to))
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    String.format("Transition non autorisée : %s → %s", from, to));
    }

    private void addCommentInternal(DemandeChangement d, String contenu, Long auteurId) {
        CommentaireChangement c = CommentaireChangement.builder()
                .contenu(contenu).demande(d).dateCreation(LocalDateTime.now())
                .auteur(auteurId != null ? userRepo.getReferenceById(auteurId) : null)
                .build();
        d.getCommentaires().add(c);
    }

    private DemandeChangement findOrThrow(Long id) {
        return demandeRepo.findByIdWithDetails(id)
                .orElseThrow(() -> new EntityNotFoundException("Change request not found: " + id));
    }

    @SuppressWarnings("unchecked")
    private <T extends Enum<T>> T parse(String val, Class<T> cls) {
        if (val == null || val.isBlank()) return null;
        try { return Enum.valueOf(cls, val); }
        catch (IllegalArgumentException e) { return null; }
    }
}