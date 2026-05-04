package com.clinisys.gestionpro.repository;

import com.clinisys.gestionpro.entity.CostLine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CostLineRepository extends JpaRepository<CostLine, Long> {
    void deleteAllByCharterId(Long charterId);
}