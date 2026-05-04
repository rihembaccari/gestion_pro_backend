package com.clinisys.gestionpro.dto.request;

public record TeamMemberRequest(
        Long id,
        String name,
        String roleResponsibility,
        String description
) {}