package com.example.contentieux.dto;

import com.example.contentieux.entity.enums.Fonction;
import com.example.contentieux.entity.enums.Role;
import com.example.contentieux.entity.enums.Service;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserRequest {

    // Mot de passe (optionnel — null = pas de changement)
    @Size(min = 6, message = "Minimum 6 caractères")
    private String motDePasse;

    // Rôle / Fonction / Service
    private Role     role;
    private Fonction fonction;
    private Service  service;

    // Statut
    private Boolean actif;
}