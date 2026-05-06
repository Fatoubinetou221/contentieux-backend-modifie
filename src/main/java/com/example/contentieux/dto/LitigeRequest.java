package com.example.contentieux.dto;

import com.example.contentieux.entity.enums.PreContentieux;
import com.example.contentieux.entity.enums.Statut;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class LitigeRequest {

    @NotBlank(message = "La référence est obligatoire")
    private String reference;

    @NotBlank(message = "Le nom de l'affaire est obligatoire")
    private String nomAffaire;

    @NotNull(message = "Le statut est obligatoire")
    private Statut statut;

    @NotNull(message = "Le type pré-contentieux/contentieux est obligatoire")
    private PreContentieux preContentieux;

    private Boolean litigeADeclarer;

    @NotNull(message = "La date d'ouverture est obligatoire")
    private LocalDate dateOuverture;

    private LocalDate dateCloture;
    private Integer exerciceCourant;
    private String themePrincipal;
    private String motsCles;

    @NotBlank(message = "L'objet du litige est obligatoire")
    private String objetLitige;

    private String resume;
    private String analyseGlobale;
    private String commentaireGeneral;

    @Valid
    private PartiesDTO parties;

    @Valid
    private DecisionDTO decision;

    @Valid
    private ProcedureDTO procedure;
}
