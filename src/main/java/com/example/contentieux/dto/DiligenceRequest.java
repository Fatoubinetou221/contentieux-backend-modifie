package com.example.contentieux.dto;
 
import com.example.contentieux.entity.enums.StatutDiligence;
import com.example.contentieux.entity.enums.TypeDiligence;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
 
import java.time.LocalDate;
 
// ── REQUEST ───────────────────────────────────────────────────
@Getter @Setter
public class DiligenceRequest {
 
    @NotBlank(message = "La référence est obligatoire")
    private String reference;
 
    @NotBlank(message = "Le titre est obligatoire")
    private String titre;
 
    @NotBlank(message = "L'objet est obligatoire")
    private String objet;
 
    @NotNull(message = "Le type est obligatoire")
    private TypeDiligence typeDiligence;
 
    private String        client;
    private String        autresParties;
    private String        situation;
    private String        nature;
    private String        imputation;
 
    @NotNull(message = "La date est obligatoire")
    private LocalDate     dateDiligence;
    private LocalDate     echeance;
    private LocalDate     dateExecution;
 
    private StatutDiligence statut;
    private Long            litigeId;
}