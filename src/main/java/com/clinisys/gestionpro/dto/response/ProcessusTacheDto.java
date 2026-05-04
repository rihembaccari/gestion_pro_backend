package com.clinisys.gestionpro.dto.response;

import com.clinisys.gestionpro.entity.Tache;
import com.clinisys.gestionpro.entity.User;
import lombok.*;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProcessusTacheDto {

    private Long      id;
    private String    nom;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String    statut;
    private Long      raciRId;  private String raciRNom;
    private Long      raciAId;  private String raciANom;
    private Long      raciCId;  private String raciCNom;
    private Long      raciIId;  private String raciINom;

    public static ProcessusTacheDto from(Tache t) {
        return ProcessusTacheDto.builder()
                .id(t.getId())
                .nom(t.getTitre())
                .dateDebut(t.getDateDebut())
                .dateFin(t.getDateFin())
                .statut(t.getStatut())
                .raciRId (t.getRaciR() != null ? t.getRaciR().getId()  : null)
                .raciRNom(t.getRaciR() != null ? fullName(t.getRaciR()) : null)
                .raciAId (t.getRaciA() != null ? t.getRaciA().getId()  : null)
                .raciANom(t.getRaciA() != null ? fullName(t.getRaciA()) : null)
                .raciCId (t.getRaciC() != null ? t.getRaciC().getId()  : null)
                .raciCNom(t.getRaciC() != null ? fullName(t.getRaciC()) : null)
                .raciIId (t.getRaciI() != null ? t.getRaciI().getId()  : null)
                .raciINom(t.getRaciI() != null ? fullName(t.getRaciI()) : null)
                .build();
    }

    private static String fullName(User u) {
        if (u == null) return null;
        String p = u.getPrenom() != null ? u.getPrenom() : "";
        String n = u.getNom()    != null ? u.getNom()    : "";
        return (p + " " + n).trim();
    }
}