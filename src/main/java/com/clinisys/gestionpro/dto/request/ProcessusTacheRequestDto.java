package com.clinisys.gestionpro.dto.request;

import lombok.*;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ProcessusTacheRequestDto {

    private Long      id;        // null = new tache, non-null = update existing
    private String    nom;       // maps to Tache.titre
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String    statut;
    private Long      raciRId;
    private Long      raciAId;
    private Long      raciCId;
    private Long      raciIId;
}