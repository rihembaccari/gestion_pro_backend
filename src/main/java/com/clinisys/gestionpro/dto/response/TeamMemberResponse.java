package com.clinisys.gestionpro.dto.response;

public record TeamMemberResponse(
        Long id,
        String name,
        String roleResponsibility,
        String description
) {}