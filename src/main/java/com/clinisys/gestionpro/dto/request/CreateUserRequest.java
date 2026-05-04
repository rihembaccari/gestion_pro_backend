package com.clinisys.gestionpro.dto.request;

import lombok.Data;

@Data
public class CreateUserRequest {
    private String email;
    private String password;
    private String nom;
    private String prenom;
    private String role;   // "ADMIN" or "CHEF_PROJET"
}