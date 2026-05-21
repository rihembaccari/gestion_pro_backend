package com.clinisys.gestionpro.entity;

import com.clinisys.gestionpro.entity.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "demandes_changement")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DemandeChangement {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_changement_string", unique = true, length = 20)
    private String idChangementString;  // CHG-2026-0001

    @Column(nullable = false)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "justification_metier", columnDefinition = "TEXT")
    private String justificationMetier;

    @Column(name = "impact_estime", columnDefinition = "TEXT")
    private String impactEstime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutChangement statut = StatutChangement.EN_ATTENTE;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_changement")
    private TypeChangement typeChangement;

    @Enumerated(EnumType.STRING)
    private Urgence urgence;

    @Enumerated(EnumType.STRING)
    @Column(name = "impact_changement")
    private ImpactChangement impactChangement;

    @Column(name = "module_erp")
    private String moduleErp;

    @Column(name = "effort_estime")
    private String effortEstime;

    @Column(name = "date_livraison_prevue")
    private LocalDate dateLivraisonPrevue;

    @Column(name = "date_soumission")
    @Builder.Default
    private LocalDateTime dateSoumission = LocalDateTime.now();

    @Column(name = "date_approbation")
    private LocalDateTime dateApprobation;

    @Column(name = "date_cloture")
    private LocalDateTime dateCloture;

    // ── Relations ─────────────────────────────────────────────
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projet_id", nullable = false)
    private Projet projet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demandeur_id")
    private User demandeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chef_projet_assigne_id")
    private User chefProjetAssigne;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "developpeur_id")
    private User developpeur;

    @OneToMany(mappedBy = "demande", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CommentaireChangement> commentaires = new ArrayList<>();

    @OneToMany(mappedBy = "demande", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<FichierJointChangement> fichiersJoints = new ArrayList<>();
}