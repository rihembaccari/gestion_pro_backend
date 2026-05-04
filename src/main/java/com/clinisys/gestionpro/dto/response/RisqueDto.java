package com.clinisys.gestionpro.dto.response;

import com.clinisys.gestionpro.entity.Risque;
import com.clinisys.gestionpro.entity.enums.*;
import lombok.*;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RisqueDto {

    private Long         id;
    private String       description;
    private Probabilite  probabilite;
    private Impact       impact;
    private NiveauRisque niveauRisque;
    private String       planMitigation;
    private String       planContingence;
    private Long         responsableId;
    private String       responsableNom;
    private StatutRisque statut;
    private LocalDate    dateIdentification;
    private Long         projetId;
    private String       projetNom;

    public static RisqueDto from(Risque r) {
        String respNom = null;
        if (r.getResponsable() != null) {
            String p = r.getResponsable().getPrenom() != null ? r.getResponsable().getPrenom() : "";
            String n = r.getResponsable().getNom()    != null ? r.getResponsable().getNom()    : "";
            respNom = (p + " " + n).trim();
        }
        return RisqueDto.builder()
                .id(r.getId())
                .description(r.getDescription())
                .probabilite(r.getProbabilite())
                .impact(r.getImpact())
                .niveauRisque(r.getNiveauRisque())
                .planMitigation(r.getPlanMitigation())
                .planContingence(r.getPlanContingence())
                .responsableId(r.getResponsable() != null ? r.getResponsable().getId() : null)
                .responsableNom(respNom)
                .statut(r.getStatut())
                .dateIdentification(r.getDateIdentification())
                .projetId(r.getProjet() != null ? r.getProjet().getId() : null)
                .projetNom(r.getProjet() != null ? r.getProjet().getNom() : null)
                .build();
    }
}