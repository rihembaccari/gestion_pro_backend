package com.clinisys.gestionpro.dto.response;

import java.math.BigDecimal;

public record CostLineResponse(
        Long id,
        String costType,
        String vendorLaborName,
        BigDecimal rate,
        Integer qty,
        BigDecimal amount    // Validated and stored amount
) {}