package com.clinisys.gestionpro.dto.request;

import com.clinisys.gestionpro.entity.enums.*;
import lombok.*;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RisqueRequestDto {
    private String       description;
    private Probabilite  probabilite;
    private Impact       impact;
    private String       planMitigation;
    private String       planContingence;
    private Long         responsableId;
    private StatutRisque statut;
    private LocalDate    dateIdentification;
}