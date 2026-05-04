package com.clinisys.gestionpro.dto.request;

import com.clinisys.gestionpro.dto.LigneFacturationDTO;
import com.clinisys.gestionpro.dto.LigneReglementDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public class ProjetRequest {

    @NotBlank(message = "Le nom du projet est obligatoire")
    private String nom;

    private String description;

    private Long chefProjetId;   // optional — chef not always required

    private BigDecimal budgetPrevu;

    private LocalDate dateDebut;

    private LocalDate dateFinPrevue;

    @NotNull(message = "Le statut est obligatoire")   // NotNull for Long, NOT NotBlank
    private Long statutId;

    private Long regionId;

    @Valid
    private List<LigneFacturationDTO> lignesFacturation = new ArrayList<>();

    @Valid
    private List<LigneReglementDTO> lignesReglement = new ArrayList<>();
}