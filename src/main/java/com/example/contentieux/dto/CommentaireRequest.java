package com.example.contentieux.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentaireRequest {

    @NotBlank(message = "Le contenu est obligatoire")
    private String contenu;
}
