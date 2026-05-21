package com.clinisys.gestionpro.dto.request;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CommentaireRequestDto {
    private String contenu;
    private Long   auteurId;
}