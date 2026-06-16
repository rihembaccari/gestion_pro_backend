package com.clinisys.gestionpro.dto.response;

import com.clinisys.gestionpro.entity.*;
import com.clinisys.gestionpro.entity.enums.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DemandeChangementDto {

    private Long              id;
    private String            idChangementString;
    private String            titre;
    private String            description;
    private String            justificationMetier;
    private String            impactEstime;
    private StatutChangement  statut;
    private TypeChangement    typeChangement;
    private Urgence           urgence;
    private ImpactChangement  impactChangement;
    private String            moduleErp;
    private String            effortEstime;
    private LocalDate         dateLivraisonPrevue;
    private LocalDateTime     dateSoumission;
    private LocalDateTime     dateApprobation;
    private LocalDateTime     dateCloture;
    private Long              projetId;
    private String            projetNom;
    private Long              demandeurId;
    private String            demandeurNom;
    private Long              chefProjetAssigneId;
    private String            chefProjetAssigneNom;
    private Long              developpeurId;
    private String            developpeurNom;
    private List<CommentaireDto> commentaires;
    private List<FichierInfo>    fichiersJoints;

    public static DemandeChangementDto from(DemandeChangement d) {
        // Safe collection access — may be empty if not fetched
        List<CommentaireDto> comments = new ArrayList<>();
        try {
            if (d.getCommentaires() != null) {
                comments = d.getCommentaires().stream()
                        .map(CommentaireDto::from)
                        .collect(Collectors.toList());
            }
        } catch (Exception ignored) {}

        List<FichierInfo> fichiers = new ArrayList<>();
        try {
            if (d.getFichiersJoints() != null) {
                fichiers = d.getFichiersJoints().stream()
                        .map(FichierInfo::from)
                        .collect(Collectors.toList());
            }
        } catch (Exception ignored) {}

        return DemandeChangementDto.builder()
                .id(d.getId())
                .idChangementString(d.getIdChangementString())
                .titre(d.getTitre())
                .description(d.getDescription())
                .justificationMetier(d.getJustificationMetier())
                .impactEstime(d.getImpactEstime())
                .statut(d.getStatut())
                .typeChangement(d.getTypeChangement())
                .urgence(d.getUrgence())
                .impactChangement(d.getImpactChangement())
                .moduleErp(d.getModuleErp())
                .effortEstime(d.getEffortEstime())
                .dateLivraisonPrevue(d.getDateLivraisonPrevue())
                .dateSoumission(d.getDateSoumission())
                .dateApprobation(d.getDateApprobation())
                .dateCloture(d.getDateCloture())
                .projetId(d.getProjet() != null ? d.getProjet().getId() : null)
                .projetNom(d.getProjet() != null ? d.getProjet().getNom() : null)
                .demandeurId(d.getDemandeur() != null ? d.getDemandeur().getId() : null)
                .demandeurNom(fullName(d.getDemandeur()))
                .chefProjetAssigneId(d.getChefProjetAssigne() != null ? d.getChefProjetAssigne().getId() : null)
                .chefProjetAssigneNom(fullName(d.getChefProjetAssigne()))
                .developpeurId(d.getDeveloppeur() != null ? d.getDeveloppeur().getId() : null)
                .developpeurNom(fullName(d.getDeveloppeur()))
                .commentaires(comments)
                .fichiersJoints(fichiers)
                .build();
    }

    private static String fullName(User u) {
        if (u == null) return null;
        return ((u.getPrenom() != null ? u.getPrenom() : "") + " " +
                (u.getNom()    != null ? u.getNom()    : "")).trim();
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CommentaireDto {
        private Long   id;
        private String contenu;
        private String auteurNom;
        private String dateCreation;

        public static CommentaireDto from(CommentaireChangement c) {
            String auteur = "System";
            try {
                if (c.getAuteur() != null) {
                    auteur = ((c.getAuteur().getPrenom() != null ? c.getAuteur().getPrenom() : "") + " " +
                            (c.getAuteur().getNom()    != null ? c.getAuteur().getNom()    : "")).trim();
                }
            } catch (Exception ignored) {}
            return CommentaireDto.builder()
                    .id(c.getId())
                    .contenu(c.getContenu())
                    .auteurNom(auteur)
                    .dateCreation(c.getDateCreation() != null ? c.getDateCreation().toString() : "")
                    .build();
        }
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class FichierInfo {
        private Long   id;
        private String nomFichier;
        private String typeMime;
        private String cheminStockage;

        public static FichierInfo from(FichierJointChangement f) {
            return FichierInfo.builder()
                    .id(f.getId())
                    .nomFichier(f.getNomFichier())
                    .typeMime(f.getTypeMime())
                    .cheminStockage(f.getCheminStockage())
                    .build();
        }
    }
}