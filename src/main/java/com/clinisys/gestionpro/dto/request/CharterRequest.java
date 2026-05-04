// The full payload sent when creating OR updating a charter.
// The frontend sends ALL sections at once in one save operation.
package com.clinisys.gestionpro.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CharterRequest(

        // Project ID — identifies which project this charter belongs to
        // @NotNull ensures the frontend always sends this
        @NotNull Long projetId,

        // Section 1 — General Info
        String projectSponsor,

        // Section 2 — Scope
        String withinScope,
        String outsideScope,

        // Section 3 — Resources
        String specialNeeds,
        List<MilestoneRequest> milestones,
        List<TeamMemberRequest> teamMembers,
        List<CostLineRequest> costLines,

        // Section 4 — Risk & Constraints
        String risks,
        String constraints,
        String assumptions
) {}