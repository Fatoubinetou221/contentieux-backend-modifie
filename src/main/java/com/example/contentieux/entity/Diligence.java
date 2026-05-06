package com.example.contentieux.entity;

import com.example.contentieux.entity.enums.StatutDiligence;
import com.example.contentieux.entity.enums.TypeDiligence;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "diligences")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Diligence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String reference;

    @Column(nullable = false)
    private String titre;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String objet;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_diligence", nullable = false, length = 30)
    private TypeDiligence typeDiligence;

    @Column(length = 255)
    private String client;

    @Column(name = "autres_parties", columnDefinition = "TEXT")
    private String autresParties;

    @Column(columnDefinition = "TEXT")
    private String situation;

    @Column(length = 255)
    private String nature;

    @Column(length = 150)
    private String imputation;

    @Column(name = "date_diligence", nullable = false)
    private LocalDate dateDiligence;

    @Column
    private LocalDate echeance;

    @Column(name = "date_execution")
    private LocalDate dateExecution;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatutDiligence statut = StatutDiligence.En_attente;

    @Column(name = "chemin_document", length = 500)
    private String cheminDocument;

    @Column(name = "nom_document", length = 255)
    private String nomDocument;

    @Column(name = "contenu_document", columnDefinition = "LONGTEXT")
    private String contenuDocument;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "litige_id")
    private Litige litige;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "createur_id", nullable = false)
    private Utilisateur createur;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "version_actuelle")
    private Integer versionActuelle;

    @PrePersist
    void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }

    @PreUpdate
    void onUpdate() { updatedAt = LocalDateTime.now(); }
}