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
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DemandeChangementService {

    private final DemandeChangementRepository   demandeRepo;
    private final CommentaireChangementRepository commentaireRepo;
    private final ProjetRepository              projetRepo;
    private final UserRepository                userRepo;
    private final ChangeRequestIdGeneratorService idGenerator;
    private final FileStorageService            fileStorage;

    // ── List with filters ──────────────────────────────────────
    @Transactional(readOnly = true)
    public List<DemandeChangementDto> findByProjet(Long projetId, String statut,
                                                   String urgence, String moduleErp,
                                                   Long demandeurId) {
        StatutChangement s = parse(statut,   StatutChangement.class);
        Urgence          u = parse(urgence,  Urgence.class);
        return demandeRepo.findByFilters(projetId, s, u,
                        moduleErp != null && moduleErp.isBlank() ? null : moduleErp,
                        demandeurId)
                .stream().map(DemandeChangementDto::from).collect(Collectors.toList());
    }

    // ── Detail ─────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public DemandeChangementDto getById(Long id) {
        return DemandeChangementDto.from(findOrThrow(id));
    }

    // ── Create ─────────────────────────────────────────────────
    @Transactional
    public DemandeChangementDto create(Long projetId,
                                       DemandeChangementRequestDto req,
                                       List<MultipartFile> files) {
        Projet projet = projetRepo.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found: " + projetId));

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
                .statut(StatutChangement.EN_ATTENTE)
                .build();

        if (req.getDemandeurId() != null)
            d.setDemandeur(userRepo.getReferenceById(req.getDemandeurId()));
        if (req.getChefProjetAssigneId() != null)
            d.setChefProjetAssigne(userRepo.getReferenceById(req.getChefProjetAssigneId()));

        attachFiles(d, files);
        return DemandeChangementDto.from(demandeRepo.save(d));
    }

    // ── Evaluation (approve / refuse) ──────────────────────────
    @Transactional
    public DemandeChangementDto evaluer(Long id, EvaluationRequestDto req) {
        DemandeChangement d = findOrThrow(id);

        // Validate transition
        if (d.getStatut() != StatutChangement.EN_ATTENTE &&
                d.getStatut() != StatutChangement.EN_ANALYSE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot evaluate a request with status: " + d.getStatut());
        }
        if (req.getStatut() == StatutChangement.REFUSEE &&
                (req.getCommentaire() == null || req.getCommentaire().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A comment is mandatory when refusing a change request");
        }

        d.setStatut(req.getStatut());
        d.setDateApprobation(LocalDateTime.now());

        if (req.getStatut() == StatutChangement.APPROUVEE) {
            d.setEffortEstime(req.getEffortEstime());
            d.setDateLivraisonPrevue(req.getDateLivraisonPrevue());
            if (req.getDeveloppeurId() != null)
                d.setDeveloppeur(userRepo.getReferenceById(req.getDeveloppeurId()));
        }

        // Add comment (mandatory for refusal, optional for approval)
        if (req.getCommentaire() != null && !req.getCommentaire().isBlank()) {
            CommentaireChangement c = CommentaireChangement.builder()
                    .contenu(req.getCommentaire())
                    .demande(d)
                    .auteur(req.getApprobateurId() != null ?
                            userRepo.getReferenceById(req.getApprobateurId()) : null)
                    .build();
            d.getCommentaires().add(c);
        }

        return DemandeChangementDto.from(demandeRepo.save(d));
    }

    // ── Status update (post-approval lifecycle) ────────────────
    @Transactional
    public DemandeChangementDto updateStatut(Long id, StatutUpdateRequestDto req) {
        DemandeChangement d = findOrThrow(id);
        d.setStatut(req.getStatut());
        if (req.getStatut() == StatutChangement.FERMEE)
            d.setDateCloture(LocalDateTime.now());
        return DemandeChangementDto.from(demandeRepo.save(d));
    }

    // ── Add comment ────────────────────────────────────────────
    @Transactional
    public DemandeChangementDto addComment(Long id, CommentaireRequestDto req) {
        DemandeChangement d = findOrThrow(id);
        if (req.getContenu() == null || req.getContenu().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment content is required");
        CommentaireChangement c = CommentaireChangement.builder()
                .contenu(req.getContenu())
                .demande(d)
                .auteur(req.getAuteurId() != null ?
                        userRepo.getReferenceById(req.getAuteurId()) : null)
                .build();
        d.getCommentaires().add(c);
        return DemandeChangementDto.from(demandeRepo.save(d));
    }

    // ── Delete ─────────────────────────────────────────────────
    @Transactional
    public void delete(Long id) {
        DemandeChangement d = findOrThrow(id);
        d.getFichiersJoints().forEach(f -> fileStorage.delete(f.getNomStockage()));
        demandeRepo.delete(d);
    }

    // ── Helpers ────────────────────────────────────────────────
    private DemandeChangement findOrThrow(Long id) {
        return demandeRepo.findByIdWithDetails(id)
                .orElseThrow(() -> new EntityNotFoundException("Change request not found: " + id));
    }

    private void attachFiles(DemandeChangement d, List<MultipartFile> files) {
        if (files == null) return;
        for (MultipartFile f : files) {
            if (f == null || f.isEmpty()) continue;
            FileStorageService.StoredFile stored = fileStorage.store(f);
            FichierJointChangement fj = FichierJointChangement.builder()
                    .nomFichier(stored.nomFichier())
                    .nomStockage(stored.nomStockage())
                    .typeMime(stored.typeMime())
                    .cheminStockage(stored.cheminStockage())
                    .demande(d)
                    .build();
            d.getFichiersJoints().add(fj);
        }
    }

    @SuppressWarnings("unchecked")
    private <T extends Enum<T>> T parse(String val, Class<T> cls) {
        if (val == null || val.isBlank()) return null;
        try { return Enum.valueOf(cls, val); }
        catch (IllegalArgumentException e) { return null; }
    }
}