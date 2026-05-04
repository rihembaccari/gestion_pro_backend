package com.clinisys.gestionpro.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class LigneFacturationDTO {
    private Long id;
    private String libelle;
    private LocalDate dateDebut;
    private LocalDate dateFin;
}