package com.clinisys.gestionpro.repository;

import com.clinisys.gestionpro.entity.Projet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjetRepository extends JpaRepository<Projet, Long> {

    // ADMIN — all projects
    @Query("""
        SELECT DISTINCT p FROM Projet p
        LEFT JOIN FETCH p.chefProjet
        LEFT JOIN FETCH p.statut
        LEFT JOIN FETCH p.region
        LEFT JOIN FETCH p.lignesFacturation
        LEFT JOIN FETCH p.lignesReglement
        ORDER BY p.id ASC
        """)
    List<Projet> findAllWithDetails();

    // CHEF_PROJET — only projects where they are the assigned chef (by email)
    @Query("""
        SELECT DISTINCT p FROM Projet p
        LEFT JOIN FETCH p.chefProjet cp
        LEFT JOIN FETCH p.statut
        LEFT JOIN FETCH p.region
        LEFT JOIN FETCH p.lignesFacturation
        LEFT JOIN FETCH p.lignesReglement
        WHERE cp.email = :email
        ORDER BY p.id ASC
        """)
    List<Projet> findAllByChefProjetEmail(@Param("email") String email);

    // Single project with all relations — for edit modal
    @Query("""
        SELECT DISTINCT p FROM Projet p
        LEFT JOIN FETCH p.chefProjet
        LEFT JOIN FETCH p.statut
        LEFT JOIN FETCH p.region
        LEFT JOIN FETCH p.lignesFacturation
        LEFT JOIN FETCH p.lignesReglement
        WHERE p.id = :id
        """)
    Optional<Projet> findByIdWithDetails(@Param("id") Long id);
}