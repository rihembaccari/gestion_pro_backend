package com.clinisys.gestionpro.service;

import com.clinisys.gestionpro.dto.RegionDTO;
import com.clinisys.gestionpro.entity.Region;
import com.clinisys.gestionpro.repository.RegionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RegionService {

    private final RegionRepository regionRepository;

    public List<RegionDTO> getAllRegions() {
        return regionRepository.findAll()
                .stream()
                .map(r -> new RegionDTO(r.getId(), r.getNom()))
                .collect(Collectors.toList());
    }
}