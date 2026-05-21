package com.clinisys.gestionpro.dto.request;

import com.clinisys.gestionpro.entity.enums.StatutChangement;
import lombok.*;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class EvaluationRequestDto {
    private StatutChangement statut;          // APPROUVEE or REFUSEE
    private String           commentaire;     // mandatory if REFUSEE
    private String           effortEstime;
    private LocalDate        dateLivraisonPrevue;
    private Long             developpeurId;
    private Long             approbateurId;
}