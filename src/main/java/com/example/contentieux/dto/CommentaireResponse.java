package com.example.contentieux.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class CommentaireResponse {

    private Long id;
    private String contenu;
    private LocalDateTime createdAt;
    private String auteurNom;
    private String auteurPrenom;
}
