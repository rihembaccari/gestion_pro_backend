package com.clinisys.gestionpro.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Returned after Gemini generates tasks for a project.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AiGenerationResponse {

    private String       message;
    private int          nombreTachesGenerees;
    private String       projetNom;
    private List<TacheDto> taches;
} 