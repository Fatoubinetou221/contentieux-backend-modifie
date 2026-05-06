package com.example.contentieux.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DocumentVersionResponse {
    private Long id;
    private Integer versionNumber;
    private String nomFichier;
    private String commentaire;
    private String modifiePar;
    private LocalDateTime dateModification;
}