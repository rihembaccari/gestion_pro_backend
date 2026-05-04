package com.clinisys.gestionpro.repository;

import com.clinisys.gestionpro.entity.ProjectCharter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProjectCharterRepository extends JpaRepository<ProjectCharter, Long> {

    Optional<ProjectCharter> findByProjetId(Long projetId);

    boolean existsByProjetId(Long projetId);

    // Charter + projet only — NO collections (avoids MultipleBagFetchException)
    @Query("""
        SELECT c FROM ProjectCharter c
        LEFT JOIN FETCH c.projet p
        LEFT JOIN FETCH p.chefProjet
        WHERE c.projet.id = :projetId
    """)
    Optional<ProjectCharter> findWithDetailsByProjetId(@Param("projetId") Long projetId);

    // One collection per query — loaded separately in the service
    @Query("SELECT c FROM ProjectCharter c LEFT JOIN FETCH c.milestones WHERE c.id = :id")
    Optional<ProjectCharter> findWithMilestones(@Param("id") Long id);

    @Query("SELECT c FROM ProjectCharter c LEFT JOIN FETCH c.teamMembers WHERE c.id = :id")
    Optional<ProjectCharter> findWithTeamMembers(@Param("id") Long id);

    @Query("SELECT c FROM ProjectCharter c LEFT JOIN FETCH c.costLines WHERE c.id = :id")
    Optional<ProjectCharter> findWithCostLines(@Param("id") Long id);
}