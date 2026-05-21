package com.clinisys.gestionpro.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "fichiers_joints_changement")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FichierJointChangement {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom_fichier", nullable = false)
    private String nomFichier;

    @Column(name = "nom_stockage")
    private String nomStockage;

    @Column(name = "type_mime")
    private String typeMime;

    @Column(name = "chemin_stockage")
    private String cheminStockage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "demande_id", nullable = false)
    private DemandeChangement demande;
}