package com.clinisys.gestionpro.dto.request;

import lombok.*;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TacheRequestDto {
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
    private Long      chefProjetAssigneId;
    private Long      assigneAId;
    private String    impactAutresModules;
    private String    ressourcesNecessaires;
    private String    criteresAcceptation;
    private String    commentaires;
    private String    prerequis;
}
