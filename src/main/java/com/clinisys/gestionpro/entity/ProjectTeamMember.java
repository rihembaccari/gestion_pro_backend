package com.clinisys.gestionpro.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "project_team_members")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProjectTeamMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Full name of the team member
    @Column(nullable = false)
    private String name;

    // Their role in the project (e.g. "Business Analyst", "Developer")
    @Column(name = "role_responsibility")
    private String roleResponsibility;

    // More detailed description of what they actually do
    @Column(columnDefinition = "TEXT")
    private String description;

    // Many members belong to one charter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "charter_id", nullable = false)
    private ProjectCharter charter;
}