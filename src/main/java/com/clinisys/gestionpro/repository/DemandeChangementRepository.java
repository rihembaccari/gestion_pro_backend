package com.clinisys.gestionpro.repository;

import com.clinisys.gestionpro.entity.DemandeChangement;
import com.clinisys.gestionpro.entity.enums.StatutChangement;
import com.clinisys.gestionpro.entity.enums.Urgence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface DemandeChangementRepository extends JpaRepository<DemandeChangement, Long> {

    @Query("""
        SELECT DISTINCT d FROM DemandeChangement d
        LEFT JOIN FETCH d.demandeur
        LEFT JOIN FETCH d.chefProjetAssigne
        LEFT JOIN FETCH d.developpeur
        LEFT JOIN FETCH d.commentaires c
        LEFT JOIN FETCH c.auteur
        LEFT JOIN FETCH d.fichiersJoints
        WHERE d.projet.id = :projetId
          AND (:statut    IS NULL OR d.statut    = :statut)
          AND (:urgence   IS NULL OR d.urgence   = :urgence)
          AND (:moduleErp IS NULL OR d.moduleErp = :moduleErp)
          AND (:demandeurId IS NULL OR d.demandeur.id = :demandeurId)
        ORDER BY d.dateSoumission DESC
        """)
    List<DemandeChangement> findByFilters(
            @Param("projetId")    Long projetId,
            @Param("statut")      StatutChangement statut,
            @Param("urgence")     Urgence urgence,
            @Param("moduleErp")   String moduleErp,
            @Param("demandeurId") Long demandeurId
    );

    @Query("""
        SELECT d FROM DemandeChangement d
        LEFT JOIN FETCH d.demandeur
        LEFT JOIN FETCH d.chefProjetAssigne
        LEFT JOIN FETCH d.developpeur
        LEFT JOIN FETCH d.commentaires c
        LEFT JOIN FETCH c.auteur
        LEFT JOIN FETCH d.fichiersJoints
        WHERE d.id = :id
        """)
    Optional<DemandeChangement> findByIdWithDetails(@Param("id") Long id);
}