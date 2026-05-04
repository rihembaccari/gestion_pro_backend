package com.clinisys.gestionpro.repository;

import com.clinisys.gestionpro.entity.Risque;
import com.clinisys.gestionpro.entity.enums.NiveauRisque;
import com.clinisys.gestionpro.entity.enums.StatutRisque;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface RisqueRepository extends JpaRepository<Risque, Long> {

    @Query("""
        SELECT r FROM Risque r
        LEFT JOIN FETCH r.responsable
        WHERE r.projet.id = :projetId
          AND (:statut     IS NULL OR r.statut     = :statut)
          AND (:niveau     IS NULL OR r.niveauRisque = :niveau)
          AND (:respId     IS NULL OR r.responsable.id = :respId)
        ORDER BY r.id DESC
        """)
    List<Risque> findByFilters(
            @Param("projetId") Long projetId,
            @Param("statut")   StatutRisque statut,
            @Param("niveau")   NiveauRisque niveau,
            @Param("respId")   Long respId
    );
}