package com.clinisys.gestionpro.entity;

import com.clinisys.gestionpro.entity.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "risques")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Risque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Probabilite probabilite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Impact impact;

    @Enumerated(EnumType.STRING)
    @Column(name = "niveau_risque", nullable = false)
    private NiveauRisque niveauRisque;

    @Column(name = "plan_mitigation", columnDefinition = "TEXT")
    private String planMitigation;

    @Column(name = "plan_contingence", columnDefinition = "TEXT")
    private String planContingence;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private User responsable;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutRisque statut = StatutRisque.OUVERT;

    @Column(name = "date_identification")
    private LocalDate dateIdentification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projet_id", nullable = false)
    private Projet projet;
}