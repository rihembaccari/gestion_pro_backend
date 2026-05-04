package com.clinisys.gestionpro.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.time.Year;

@Service
@RequiredArgsConstructor
public class TacheIdGeneratorService {

    private final JdbcTemplate jdbc;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public String nextId(String moduleErp) {
        String module = sanitize(moduleErp);
        int    year   = Year.now().getValue();

        jdbc.update("""
            INSERT INTO tache_sequences (module, annee, valeur)
            VALUES (?, ?, 1)
            ON CONFLICT (module, annee)
            DO UPDATE SET valeur = tache_sequences.valeur + 1
            """, module, year);

        Long seq = jdbc.queryForObject(
                "SELECT valeur FROM tache_sequences WHERE module = ? AND annee = ?",
                Long.class, module, year);

        return String.format("TSK-%s-%d-%04d", module, year, seq);
    }

    private String sanitize(String raw) {
        if (raw == null || raw.isBlank()) return "GEN";
        String clean = raw.trim().toUpperCase().replaceAll("[^A-Z0-9]", "");
        return clean.substring(0, Math.min(clean.length(), 10));
    }
}
