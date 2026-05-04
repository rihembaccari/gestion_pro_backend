package com.clinisys.gestionpro.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "project_charters")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProjectCharter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Auto-filled from Projet (read-only in form) ──────────────────────────
    // These are NOT stored here — they are fetched from the linked Projet.
    // We only store the modifiable fields.

    // ── Section 1 : General Info (modifiable) ────────────────────────────────
    @Column(name = "project_sponsor")
    private String projectSponsor;

    // ── Section 2 : Scope ────────────────────────────────────────────────────
    @Column(name = "within_scope", columnDefinition = "TEXT")
    private String withinScope;

    @Column(name = "outside_scope", columnDefinition = "TEXT")
    private String outsideScope;

    // ── Section 3 : Resources ────────────────────────────────────────────────
    @Column(name = "special_needs", columnDefinition = "TEXT")
    private String specialNeeds;

    // ── Section 4 : Risk & Constraints ───────────────────────────────────────
    @Column(name = "risks", columnDefinition = "TEXT")
    private String risks;

    @Column(name = "constraints", columnDefinition = "TEXT")
    private String constraints;

    @Column(name = "assumptions", columnDefinition = "TEXT")
    private String assumptions;

    // ── 1-to-1 with Projet ───────────────────────────────────────────────────
    // Each project has at most one charter.
    // We store the project_id as a foreign key.
    // @MapsId means the charter's PK = the projet's PK (same ID).
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_id", nullable = false, unique = true)
    private Projet projet;

    // ── One-to-Many collections ───────────────────────────────────────────────
    // CascadeType.ALL = if charter is saved/deleted, its children are too.
    // orphanRemoval = if a milestone is removed from the list, delete it from DB.
    @OneToMany(mappedBy = "charter", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Milestone> milestones = new ArrayList<>();

    @OneToMany(mappedBy = "charter", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProjectTeamMember> teamMembers = new ArrayList<>();

    @OneToMany(mappedBy = "charter", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CostLine> costLines = new ArrayList<>();

    // ── Helper methods to keep bidirectional relationships in sync ────────────
    // When adding a milestone, we also set milestone.charter = this.
    // This is needed because the owning side of the relationship is Milestone.
    public void addMilestone(Milestone m) {
        m.setCharter(this);
        milestones.add(m);
    }

    public void addTeamMember(ProjectTeamMember m) {
        m.setCharter(this);
        teamMembers.add(m);
    }

    public void addCostLine(CostLine c) {
        c.setCharter(this);
        costLines.add(c);
    }
}