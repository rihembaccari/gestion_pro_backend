package com.clinisys.gestionpro.dto.request;

import com.clinisys.gestionpro.entity.enums.StatutChangement;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class StatutUpdateRequestDto {
    private StatutChangement statut;
}