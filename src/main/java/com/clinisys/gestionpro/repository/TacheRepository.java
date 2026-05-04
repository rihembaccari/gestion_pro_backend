package com.clinisys.gestionpro.repository;

import com.clinisys.gestionpro.entity.Tache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface TacheRepository extends JpaRepository<Tache, Long> {

    @Query("""
        SELECT DISTINCT t FROM Tache t
        LEFT JOIN FETCH t.chefProjetAssigne
        LEFT JOIN FETCH t.assigneA
        LEFT JOIN FETCH t.fichiersJoints
        WHERE t.projet.id = :projetId
        ORDER BY t.id
        """)
    List<Tache> findByProjetId(@Param("projetId") Long projetId);

    Optional<Tache> findByIdTacheString(String idTacheString);

    /**
     * Updates ONLY the statut column via direct SQL.
     * This is the ONLY safe way to update a Tache that has
     * a legacy "nom NOT NULL" column not mapped in the entity —
     * any save() would generate a NULL violation on that column.
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE taches SET statut = :statut WHERE id = :id",
            nativeQuery = true)
    int updateStatutDirect(@Param("id") Long id, @Param("statut") String statut);
}