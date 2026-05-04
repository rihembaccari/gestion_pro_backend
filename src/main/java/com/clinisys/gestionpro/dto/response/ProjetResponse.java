package com.clinisys.gestionpro.dto.response;

import com.clinisys.gestionpro.dto.LigneFacturationDTO;
import com.clinisys.gestionpro.dto.LigneReglementDTO;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
public class ProjetResponse {
    private Long id;
    private String nom;
    private String description;
    private Long chefProjetId;
    private String chefProjetNomComplet;
    private BigDecimal budgetPrevu;
    private LocalDate dateDebut;
    private LocalDate dateFinPrevue;
    private Long statutId;
    private String statutCode;
    private String statutLibelle;
    private Long regionId;
    private String regionNom;
    private List<LigneFacturationDTO> lignesFacturation;
    private List<LigneReglementDTO> lignesReglement;
}