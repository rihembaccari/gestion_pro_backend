// One row in the Tentative Schedule table
package com.clinisys.gestionpro.dto.request;

import java.time.LocalDate;

public record MilestoneRequest(
        Long id,               // null if new, existing ID if updating
        String description,    // Key Milestone label
        LocalDate dateDebut,   // Start date
        LocalDate dateFin      // Complete date
) {}