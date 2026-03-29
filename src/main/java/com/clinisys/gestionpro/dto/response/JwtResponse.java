package com.clinisys.gestionpro.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private String status;  // PENDING or ACTIVE
    private String role;
}