package com.clinisys.gestionpro.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "processus")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Processus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_id", nullable = false)
    private Projet projet;

    @OneToMany(mappedBy = "processus",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    @Builder.Default
    private List<Tache> taches = new ArrayList<>();

    /** Helper to keep bidirectional link in sync */
    public void addTache(Tache t) {
        t.setProcessus(this);
        taches.add(t);
    }

    public void clearTaches() {
        taches.forEach(t -> t.setProcessus(null));
        taches.clear();
    }
}