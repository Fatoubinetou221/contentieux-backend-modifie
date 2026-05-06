package com.example.contentieux.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
public class LitigeResponse {

    private Long id;
    private String reference;
    private String nomAffaire;
    private String statut;
    private String preContentieux;
    private Boolean litigeADeclarer;
    private LocalDate dateOuverture;
    private LocalDate dateCloture;
    private Integer exerciceCourant;
    private String themePrincipal;
    private String motsCles;
    private String objetLitige;
    private String resume;
    private String analyseGlobale;
    private String commentaireGeneral;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private CreateurInfo createur;
    private PartiesInfo parties;
    private DecisionInfo decision;
    private ProcedureInfo procedure;
    private List<FichierInfo> fichiers;

    // ── Objets imbriqués ──────────────────────────────────

    @Getter
    @Setter
    @Builder
    public static class CreateurInfo {
        private Long id;
        private String nom;
        private String prenom;
        private String email;
    }

    @Getter
    @Setter
    @Builder
    public static class PartiesInfo {
        private String societeGroupe;
        private String autresSocietes;
        private String clientInterne;
        private String positionOrange;
        private String partiesAdverses;
        private String autresIntervenants;
    }

    @Getter
    @Setter
    @Builder
    public static class DecisionInfo {
        private String resultatDecision;
        private String decisionDefinitive;
        private String resumeDecision;
        private LocalDate dateDecision;
    }

    @Getter
    @Setter
    @Builder
    public static class ProcedureInfo {
        private String droitApplicable;
        private Boolean litigeAProvisionner;
        private BigDecimal montantProvision;
        private String devise;
    }

    @Getter
    @Setter
    @Builder
    public static class FichierInfo {
        private Long id;
        private String nomOriginal;
        private String categorie;
        private String mimeType;
        private Long tailleOctets;
        private LocalDateTime createdAt;
    }
}
