package com.clinisys.gestionpro.repository;

import com.clinisys.gestionpro.entity.Processus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProcessusRepository extends JpaRepository<Processus, Long> {

    @Query("""
        SELECT DISTINCT p FROM Processus p
        LEFT JOIN FETCH p.taches t
        LEFT JOIN FETCH t.raciR
        LEFT JOIN FETCH t.raciA
        LEFT JOIN FETCH t.raciC
        LEFT JOIN FETCH t.raciI
        WHERE p.projet.id = :projetId
        ORDER BY p.id
        """)
    List<Processus> findByProjetIdWithTaches(@Param("projetId") Long projetId);
}