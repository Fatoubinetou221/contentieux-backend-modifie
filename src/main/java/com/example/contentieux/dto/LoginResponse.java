package com.example.contentieux.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private String type;
    private Long   id;
    private String nom;
    private String prenom;
    private String email;
    private String role;
    private String fonction;  // ← NOUVEAU
    private String service;   // ← NOUVEAU
}