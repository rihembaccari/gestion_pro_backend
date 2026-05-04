package com.clinisys.gestionpro.entity;

import com.clinisys.gestionpro.entity.FichierJointTache;
import com.clinisys.gestionpro.entity.Processus;
import com.clinisys.gestionpro.entity.Projet;
import com.clinisys.gestionpro.entity.User;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "taches")
public class Tache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_tache_string", unique = true)
    private String idTacheString;

    @Column(nullable = false)
    private String titre;

    // Legacy Sprint 3 column — kept in sync with titre
    @Column(nullable = false)
    private String nom = "";

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String statut = "Nouvelle";

    private String priorite;
    private String moduleErp;
    private String phaseProjet;
    private String typeTache;
    private String effortEstime;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    @Column(columnDefinition = "TEXT") private String impactAutresModules;
    @Column(columnDefinition = "TEXT") private String ressourcesNecessaires;
    @Column(columnDefinition = "TEXT") private String criteresAcceptation;
    @Column(columnDefinition = "TEXT") private String commentaires;

    // ── Relations ──────────────────────────────────────────────────────
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_id", nullable = false)
    private Projet projet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processus_id")
    private Processus processus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chef_projet_assigne_id")
    private User chefProjetAssigne;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigne_a_id")
    private User assigneA;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "raci_r_id") private User raciR;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "raci_a_id") private User raciA;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "raci_c_id") private User raciC;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "raci_i_id") private User raciI;

    @ManyToMany
    @JoinTable(
            name = "tache_prerequis",
            joinColumns        = @JoinColumn(name = "tache_id"),
            inverseJoinColumns = @JoinColumn(name = "prerequis_id")
    )
    private Set<Tache> prerequis = new HashSet<>();

    @ManyToMany(mappedBy = "prerequis")
    private Set<Tache> dependantes = new HashSet<>();

    @OneToMany(mappedBy = "tache", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FichierJointTache> fichiersJoints = new ArrayList<>();

    // ── Constructors ───────────────────────────────────────────────────
    public Tache() {}

    // ── Getters ────────────────────────────────────────────────────────
    public Long              getId()                    { return id; }
    public String            getIdTacheString()         { return idTacheString; }
    public String            getTitre()                 { return titre; }
    public String            getNom()                   { return nom; }
    public String            getDescription()           { return description; }
    public String            getStatut()                { return statut; }
    public String            getPriorite()              { return priorite; }
    public String            getModuleErp()             { return moduleErp; }
    public String            getPhaseProjet()           { return phaseProjet; }
    public String            getTypeTache()             { return typeTache; }
    public String            getEffortEstime()          { return effortEstime; }
    public LocalDate         getDateDebut()             { return dateDebut; }
    public LocalDate         getDateFin()               { return dateFin; }
    public String            getImpactAutresModules()   { return impactAutresModules; }
    public String            getRessourcesNecessaires() { return ressourcesNecessaires; }
    public String            getCriteresAcceptation()   { return criteresAcceptation; }
    public String            getCommentaires()          { return commentaires; }
    public Projet            getProjet()                { return projet; }
    public Processus         getProcessus()             { return processus; }
    public User              getChefProjetAssigne()     { return chefProjetAssigne; }
    public User              getAssigneA()              { return assigneA; }
    public User              getRaciR()                 { return raciR; }
    public User              getRaciA()                 { return raciA; }
    public User              getRaciC()                 { return raciC; }
    public User              getRaciI()                 { return raciI; }
    public Set<Tache>        getPrerequis()             { return prerequis; }
    public Set<Tache>        getDependantes()           { return dependantes; }
    public List<FichierJointTache> getFichiersJoints() { return fichiersJoints; }

    // ── Setters ────────────────────────────────────────────────────────
    public void setId(Long v)                              { this.id = v; }
    public void setIdTacheString(String v)                 { this.idTacheString = v; }
    public void setTitre(String v)                         { this.titre = v; this.nom = (v != null ? v : ""); }
    public void setNom(String v)                           { this.nom = v; }
    public void setDescription(String v)                   { this.description = v; }
    public void setStatut(String v)                        { this.statut = v; }
    public void setPriorite(String v)                      { this.priorite = v; }
    public void setModuleErp(String v)                     { this.moduleErp = v; }
    public void setPhaseProjet(String v)                   { this.phaseProjet = v; }
    public void setTypeTache(String v)                     { this.typeTache = v; }
    public void setEffortEstime(String v)                  { this.effortEstime = v; }
    public void setDateDebut(LocalDate v)                  { this.dateDebut = v; }
    public void setDateFin(LocalDate v)                    { this.dateFin = v; }
    public void setImpactAutresModules(String v)           { this.impactAutresModules = v; }
    public void setRessourcesNecessaires(String v)         { this.ressourcesNecessaires = v; }
    public void setCriteresAcceptation(String v)           { this.criteresAcceptation = v; }
    public void setCommentaires(String v)                  { this.commentaires = v; }
    public void setProjet(Projet v)                        { this.projet = v; }
    public void setProcessus(Processus v)                  { this.processus = v; }
    public void setChefProjetAssigne(User v)               { this.chefProjetAssigne = v; }
    public void setAssigneA(User v)                        { this.assigneA = v; }
    public void setRaciR(User v)                           { this.raciR = v; }
    public void setRaciA(User v)                           { this.raciA = v; }
    public void setRaciC(User v)                           { this.raciC = v; }
    public void setRaciI(User v)                           { this.raciI = v; }
    public void setPrerequis(Set<Tache> v)                 { this.prerequis = v; }
    public void setDependantes(Set<Tache> v)               { this.dependantes = v; }
    public void setFichiersJoints(List<FichierJointTache> v) { this.fichiersJoints = v; }
}