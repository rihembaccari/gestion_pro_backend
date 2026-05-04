package com.clinisys.gestionpro.dto.response;

import com.clinisys.gestionpro.entity.FichierJointTache;
import com.clinisys.gestionpro.entity.Tache;
import lombok.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TacheDto {

    private Long      id;
    private String    idTacheString;
    private String    titre;
    private String    description;
    private String    statut;
    private String    priorite;
    private String    moduleErp;
    private String    phaseProjet;
    private String    typeTache;
    private String    effortEstime;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String    impactAutresModules;
    private String    ressourcesNecessaires;
    private String    criteresAcceptation;
    private String    commentaires;

    private Long   projetId;
    private String projetNom;

    private Long   chefProjetAssigneId;
    private String chefProjetAssigneNom;
    private Long   assigneAId;
    private String assigneANom;

    private Long   raciRId; private String raciRNom;
    private Long   raciAId; private String raciANom;
    private Long   raciCId; private String raciCNom;
    private Long   raciIId; private String raciINom;

    private String prerequisIds;
    private List<FichierInfo> fichiersJoints;

    public static TacheDto from(Tache t) {
        String prerequis = t.getPrerequis() == null ? "" :
                t.getPrerequis().stream()
                        .map(p -> p.getIdTacheString() != null ? p.getIdTacheString() : String.valueOf(p.getId()))
                        .collect(Collectors.joining(", "));

        return TacheDto.builder()
                .id(t.getId())
                .idTacheString(t.getIdTacheString())
                .titre(t.getTitre())
                .description(t.getDescription())
                .statut(t.getStatut())
                .priorite(t.getPriorite())
                .moduleErp(t.getModuleErp())
                .phaseProjet(t.getPhaseProjet())
                .typeTache(t.getTypeTache())
                .effortEstime(t.getEffortEstime())
                .dateDebut(t.getDateDebut())
                .dateFin(t.getDateFin())
                .impactAutresModules(t.getImpactAutresModules())
                .ressourcesNecessaires(t.getRessourcesNecessaires())
                .criteresAcceptation(t.getCriteresAcceptation())
                .commentaires(t.getCommentaires())
                .projetId(t.getProjet() != null ? t.getProjet().getId() : null)
                .projetNom(t.getProjet() != null ? t.getProjet().getNom() : null)
                .chefProjetAssigneId(t.getChefProjetAssigne() != null ? t.getChefProjetAssigne().getId() : null)
                .chefProjetAssigneNom(fullName(t.getChefProjetAssigne()))
                .assigneAId(t.getAssigneA() != null ? t.getAssigneA().getId() : null)
                .assigneANom(fullName(t.getAssigneA()))
                .raciRId(t.getRaciR() != null ? t.getRaciR().getId() : null)
                .raciRNom(fullName(t.getRaciR()))
                .raciAId(t.getRaciA() != null ? t.getRaciA().getId() : null)
                .raciANom(fullName(t.getRaciA()))
                .raciCId(t.getRaciC() != null ? t.getRaciC().getId() : null)
                .raciCNom(fullName(t.getRaciC()))
                .raciIId(t.getRaciI() != null ? t.getRaciI().getId() : null)
                .raciINom(fullName(t.getRaciI()))
                .prerequisIds(prerequis)
                .fichiersJoints(t.getFichiersJoints() == null ? List.of() :
                        t.getFichiersJoints().stream().map(FichierInfo::from).toList())
                .build();
    }

    private static String fullName(com.clinisys.gestionpro.entity.User u) {
        if (u == null) return null;
        String p = u.getPrenom() != null ? u.getPrenom() : "";
        String n = u.getNom()    != null ? u.getNom()    : "";
        return (p + " " + n).trim();
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class FichierInfo {
        private Long   id;
        private String nomFichier;
        private String typeMime;
        private String cheminStockage;

        public static FichierInfo from(FichierJointTache f) {
            return FichierInfo.builder()
                    .id(f.getId())
                    .nomFichier(f.getNomFichier())
                    .typeMime(f.getTypeMime())
                    .cheminStockage(f.getCheminStockage())
                    .build();
        }
    }
}
