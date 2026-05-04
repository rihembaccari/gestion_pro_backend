package com.clinisys.gestionpro.dto.response;

import java.time.LocalDate;

public record MilestoneResponse(
        Long id,
        String description,
        LocalDate dateDebut,
        LocalDate dateFin
) {}