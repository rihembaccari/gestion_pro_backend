package com.clinisys.gestionpro.repository;

import com.clinisys.gestionpro.entity.Milestone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MilestoneRepository extends JpaRepository<Milestone, Long> {
    // Delete all milestones for a charter in one query
    // Used when replacing milestones during a charter update
    void deleteAllByCharterId(Long charterId);
}