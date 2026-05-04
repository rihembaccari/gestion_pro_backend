package com.clinisys.gestionpro.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "milestones")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Milestone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The name/description of the milestone
    // e.g. "Finalize Project Plan", "UAT", "Go Live"
    @Column(nullable = false)
    private String description;

    // Start date of the milestone
    @Column(name = "date_debut")
    private LocalDate dateDebut;

    // Completion date of the milestone
    @Column(name = "date_fin")
    private LocalDate dateFin;

    // Many milestones belong to one charter
    // @JoinColumn = the FK column in the milestones table
    // This is the OWNING side of the relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "charter_id", nullable = false)
    private ProjectCharter charter;
}