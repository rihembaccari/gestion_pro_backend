package com.clinisys.gestionpro.dto.response;

import com.clinisys.gestionpro.entity.Processus;
import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProcessusDto {

    private Long                    id;
    private String                  nom;
    private List<ProcessusTacheDto> taches;

    public static ProcessusDto from(Processus p) {
        return ProcessusDto.builder()
                .id(p.getId())
                .nom(p.getNom())
                .taches(p.getTaches().stream()
                        .map(ProcessusTacheDto::from)
                        .toList())
                .build();
    }
}