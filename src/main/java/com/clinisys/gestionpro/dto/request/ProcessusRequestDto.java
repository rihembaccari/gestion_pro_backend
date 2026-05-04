package com.clinisys.gestionpro.dto.request;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ProcessusRequestDto {

    private String                         nom;
    private List<ProcessusTacheRequestDto> taches;
}