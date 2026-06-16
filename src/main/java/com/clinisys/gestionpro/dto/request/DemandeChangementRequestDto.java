package com.clinisys.gestionpro.dto.request;

import com.clinisys.gestionpro.entity.enums.*;
import lombok.*;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class DemandeChangementRequestDto {
    private String           titre;
    private String           description;
    private String           justificationMetier;
    private String           impactEstime;
    private TypeChangement   typeChangement;
    private Urgence          urgence;
    private ImpactChangement impactChangement;
    private String           moduleErp;
    private String           effortEstime;
    private LocalDate        dateLivraisonPrevue;
    private Long             demandeurId;
    private Long             chefProjetAssigneId;
}