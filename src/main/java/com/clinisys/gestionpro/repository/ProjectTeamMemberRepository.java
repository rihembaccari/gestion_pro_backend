package com.clinisys.gestionpro.repository;

import com.clinisys.gestionpro.entity.ProjectTeamMember;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectTeamMemberRepository extends JpaRepository<ProjectTeamMember, Long> {
    void deleteAllByCharterId(Long charterId);
}



