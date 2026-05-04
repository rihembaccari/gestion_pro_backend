package com.clinisys.gestionpro.dto.response;

// Full charter data returned to the frontend after GET or save.
// Includes the read-only project fields (name, dates, manager)
// which come from the linked Projet entity.

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CharterResponse(

        Long id,               // Charter ID (null if charter doesn't exist yet)
        Long projetId,

        // Read-only fields auto-filled from Projet
        String projectName,
        LocalDate startDate,
        LocalDate expectedCompletionDate,
        String projectManager,

        // Editable fields
        String projectSponsor,
        String withinScope,
        String outsideScope,
        String specialNeeds,
        String risks,
        String constraints,
        String assumptions,

        // Dynamic table collections
        List<MilestoneResponse> milestones,
        List<TeamMemberResponse> teamMembers,
        List<CostLineResponse> costLines,

        // Calculated total — sum of all costLine.amount values
        // Computed in service, returned for display
        BigDecimal totalCosts
) {}