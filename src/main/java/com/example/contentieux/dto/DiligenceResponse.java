package com.example.contentieux.dto;
 
import com.example.contentieux.entity.enums.StatutDiligence;
import com.example.contentieux.entity.enums.TypeDiligence;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
 
import java.time.LocalDate;
import java.time.LocalDateTime;

// ── RESPONSE ──────────────────────────────────────────────────
@Getter @Setter @Builder
public class DiligenceResponse {
    private Long            id;
    private String          reference;
    private String          titre;
    private String          objet;
    private String          typeDiligence;
    private String          client;
    private String          autresParties;
    private String          situation;
    private String          nature;
    private String          imputation;
    private LocalDate       dateDiligence;
    private LocalDate       echeance;
    private LocalDate       dateExecution;
    private String          statut;
    private String          nomDocument;
    private boolean         documentGenere;
    private String contenuDocument;
    private Long            litigeId;
    private String          litigeReference;
    private String          createurNom;
    private String          createurPrenom;
    private LocalDateTime   createdAt;
    private LocalDateTime   updatedAt;
}