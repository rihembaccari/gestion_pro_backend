package com.clinisys.gestionpro.entity;

import com.clinisys.gestionpro.entity.Tache;
import jakarta.persistence.*;

@Entity
@Table(name = "fichiers_joints_tache")
public class FichierJointTache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomFichier;    // original filename shown to user

    private String nomStockage;   // UUID-based name on disk

    private String typeMime;

    private String cheminStockage; // relative path from upload root

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tache_id", nullable = false)
    private Tache tache;

    // ── Constructors ───────────────────────────────────────────────────
    public FichierJointTache() {}

    public FichierJointTache(Long id, String nomFichier, String nomStockage,
                             String typeMime, String cheminStockage, Tache tache) {
        this.id             = id;
        this.nomFichier     = nomFichier;
        this.nomStockage    = nomStockage;
        this.typeMime       = typeMime;
        this.cheminStockage = cheminStockage;
        this.tache          = tache;
    }

    // ── Getters ────────────────────────────────────────────────────────
    public Long   getId()             { return id; }
    public String getNomFichier()     { return nomFichier; }
    public String getNomStockage()    { return nomStockage; }
    public String getTypeMime()       { return typeMime; }
    public String getCheminStockage() { return cheminStockage; }
    public Tache  getTache()          { return tache; }

    // ── Setters ────────────────────────────────────────────────────────
    public void setId(Long v)              { this.id = v; }
    public void setNomFichier(String v)    { this.nomFichier = v; }
    public void setNomStockage(String v)   { this.nomStockage = v; }
    public void setTypeMime(String v)      { this.typeMime = v; }
    public void setCheminStockage(String v){ this.cheminStockage = v; }
    public void setTache(Tache v)          { this.tache = v; }
}