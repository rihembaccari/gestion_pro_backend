package com.clinisys.gestionpro.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.time.Year;

@Service
@RequiredArgsConstructor
public class ChangeRequestIdGeneratorService {

    private final JdbcTemplate jdbc;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public String nextId() {
        int year = Year.now().getValue();
        jdbc.update("""
            INSERT INTO changement_sequences (annee, valeur)
            VALUES (?, 1)
            ON CONFLICT (annee) DO UPDATE
            SET valeur = changement_sequences.valeur + 1
            """, year);
        Long seq = jdbc.queryForObject(
                "SELECT valeur FROM changement_sequences WHERE annee = ?",
                Long.class, year);
        return String.format("CHG-%d-%04d", year, seq);
    }
}