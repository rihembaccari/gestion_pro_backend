package com.clinisys.gestionpro.dto.request;

import java.math.BigDecimal;

public record CostLineRequest(
        Long id,
        String costType,
        String vendorLaborName,
        BigDecimal rate,
        Integer qty,
        BigDecimal amount    // Frontend-calculated, backend-validated
) {}
