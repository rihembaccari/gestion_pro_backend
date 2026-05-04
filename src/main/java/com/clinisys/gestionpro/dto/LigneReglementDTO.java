package com.clinisys.gestionpro.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class LigneReglementDTO {
    private Long id;
    private String libelle;
    private LocalDate dateEcheance;
    private BigDecimal montant;
}