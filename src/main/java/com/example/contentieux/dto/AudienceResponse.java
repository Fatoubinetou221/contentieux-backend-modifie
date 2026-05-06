package com.example.contentieux.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class AudienceResponse {

    private Long          id;
    private LocalDate     dateAudience;
    private String        typeAudience;
    private String        lieuAudience;
    private String        noteAudience;

    // Infos du litige associé
    private Long          litigeId;
    private String        litigeReference;
    private String        litigeNomAffaire;
    private String        litigeStatut;
    private String        partiesAdverses;

    // Créateur du litige
    private Long          createurId;
    private String        createurNom;
    private String        createurPrenom;
    private String        createurService;
    private String        createurFonction;

    private LocalDateTime createdAt;
}