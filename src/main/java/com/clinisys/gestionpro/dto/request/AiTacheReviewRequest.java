package com.clinisys.gestionpro.dto.request;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Sent by the admin when reviewing a single AI-generated task.
 * action = "ACCEPT" | "REFUSE" | "CHANGE"
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AiTacheReviewRequest {

    /** ACCEPT, REFUSE, or CHANGE */
    private String action;

    // ── Fields below used only when action = CHANGE ──
    private String titre;
    private String description;
    private String priorite;
    private String phaseProjet;
    private String typeTache;
    private String effortEstime;
    private String moduleErp;
}