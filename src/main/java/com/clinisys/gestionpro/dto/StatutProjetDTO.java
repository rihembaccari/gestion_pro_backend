package com.clinisys.gestionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatutProjetDTO {
    private Long id;
    private String code;
    private String libelle;
}