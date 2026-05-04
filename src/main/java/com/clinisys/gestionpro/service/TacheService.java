package com.clinisys.gestionpro.service;

import com.clinisys.gestionpro.dto.request.TacheRequestDto;
import com.clinisys.gestionpro.dto.response.TacheDto;
import com.clinisys.gestionpro.entity.*;
import com.clinisys.gestionpro.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TacheService {

    private final TacheRepository         tacheRepo;
    private final ProjetRepository        projetRepo;
    private final UserRepository          userRepo;
    private final TacheIdGeneratorService idGenerator;
    private final FileStorageService      fileStorage;

    @Transactional(readOnly = true)
    public List<TacheDto> findByProjet(Long projetId, String statut,
                                       Long assigneAId, String priorite) {
        return tacheRepo.findByProjetId(projetId).stream()
                .filter(t -> statut     == null || statut.equals(t.getStatut()))
                .filter(t -> priorite   == null || priorite.equals(t.getPriorite()))
                .filter(t -> assigneAId == null ||
                        (t.getAssigneA() != null && assigneAId.equals(t.getAssigneA().getId())))
                .map(TacheDto::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TacheDto getById(Long id) {
        return TacheDto.from(findOrThrow(id));
    }

    @Transactional
    public TacheDto create(Long projetId, TacheRequestDto req, List<MultipartFile> files) {
        Projet projet = projetRepo.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found: " + projetId));

        Tache tache = new Tache();
        tache.setProjet(projet);
        tache.setIdTacheString(idGenerator.nextId(req.getModuleErp()));
        applyRequest(tache, req);
        attachFiles(tache, files);
        linkPrerequis(tache, req.getPrerequis());

        return TacheDto.from(tacheRepo.save(tache));
    }

    @Transactional
    public TacheDto update(Long id, TacheRequestDto req, List<MultipartFile> files) {
        Tache tache = findOrThrow(id);
        applyRequest(tache, req);
        attachFiles(tache, files);
        linkPrerequis(tache, req.getPrerequis());
        return TacheDto.from(tacheRepo.save(tache));
    }

    @Transactional
    public void updateStatut(Long id, String statut) {
        if (!tacheRepo.existsById(id))
            throw new EntityNotFoundException("Task not found: " + id);
        tacheRepo.updateStatutDirect(id, statut);
    }

    @Transactional
    public void delete(Long id) {
        Tache tache = findOrThrow(id);
        if (!tache.getDependantes().isEmpty()) {
            String ids = tache.getDependantes().stream()
                    .map(t -> t.getIdTacheString() != null ? t.getIdTacheString() : t.getId().toString())
                    .collect(Collectors.joining(", "));
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This task is a prerequisite for : " + ids);
        }
        tache.getFichiersJoints().forEach(f -> fileStorage.delete(f.getNomStockage()));
        tacheRepo.delete(tache);
    }

    @Transactional
    public void deleteFichier(Long tacheId, Long fichierId) {
        Tache tache = findOrThrow(tacheId);
        tache.getFichiersJoints().stream()
                .filter(f -> f.getId().equals(fichierId))
                .findFirst()
                .ifPresent(f -> {
                    fileStorage.delete(f.getNomStockage());
                    tache.getFichiersJoints().remove(f);
                });
        tacheRepo.save(tache);
    }

    private Tache findOrThrow(Long id) {
        return tacheRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task not found: " + id));
    }

    private void applyRequest(Tache t, TacheRequestDto r) {
        t.setTitre(r.getTitre());
        t.setDescription(r.getDescription());
        t.setStatut(r.getStatut() != null ? r.getStatut() : "Nouvelle");
        t.setPriorite(r.getPriorite());
        t.setModuleErp(r.getModuleErp());
        t.setPhaseProjet(r.getPhaseProjet());
        t.setTypeTache(r.getTypeTache());
        t.setEffortEstime(r.getEffortEstime());
        t.setDateDebut(r.getDateDebut());
        t.setDateFin(r.getDateFin());
        t.setImpactAutresModules(r.getImpactAutresModules());
        t.setRessourcesNecessaires(r.getRessourcesNecessaires());
        t.setCriteresAcceptation(r.getCriteresAcceptation());
        t.setCommentaires(r.getCommentaires());
        t.setChefProjetAssigne(r.getChefProjetAssigneId() != null ?
                userRepo.getReferenceById(r.getChefProjetAssigneId()) : null);
        t.setAssigneA(r.getAssigneAId() != null ?
                userRepo.getReferenceById(r.getAssigneAId()) : null);
    }

    private void attachFiles(Tache tache, List<MultipartFile> files) {
        if (files == null) return;
        for (MultipartFile f : files) {
            if (f == null || f.isEmpty()) continue;
            FileStorageService.StoredFile stored = fileStorage.store(f);
            FichierJointTache fj = new FichierJointTache();
            fj.setNomFichier(stored.nomFichier());
            fj.setNomStockage(stored.nomStockage());
            fj.setTypeMime(stored.typeMime());
            fj.setCheminStockage(stored.cheminStockage());
            fj.setTache(tache);
            tache.getFichiersJoints().add(fj);
        }
    }

    private void linkPrerequis(Tache tache, String prerequisIds) {
        tache.getPrerequis().clear();
        if (prerequisIds == null || prerequisIds.isBlank()) return;
        Arrays.stream(prerequisIds.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .forEach(idStr ->
                        tacheRepo.findByIdTacheString(idStr)
                                .ifPresent(pre -> tache.getPrerequis().add(pre)));
    }
}