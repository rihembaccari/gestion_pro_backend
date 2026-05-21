package com.clinisys.gestionpro.repository;

import com.clinisys.gestionpro.entity.CommentaireChangement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommentaireChangementRepository extends JpaRepository<CommentaireChangement, Long> {
    List<CommentaireChangement> findByDemandeIdOrderByDateCreationAsc(Long demandeId);
}