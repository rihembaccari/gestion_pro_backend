package com.clinisys.gestionpro.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "statuts_projet")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatutProjet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;   // e.g. PLANIFIE — sent to backend

    @Column(nullable = false)
    private String libelle; // e.g. Planifié — shown in dropdown

    @Column
    private Integer ordre;  // controls display order in dropdown
}