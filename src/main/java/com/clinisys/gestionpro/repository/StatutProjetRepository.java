package com.clinisys.gestionpro.repository;

import com.clinisys.gestionpro.entity.StatutProjet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StatutProjetRepository extends JpaRepository<StatutProjet, Long> {
    List<StatutProjet> findAllByOrderByOrdreAsc();
}