package com.example.contentieux.entity;

import com.example.contentieux.entity.enums.PreContentieux;
import com.example.contentieux.entity.enums.Statut;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "litiges")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Litige {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String reference;

    @Column(name = "nom_affaire", nullable = false)
    private String nomAffaire;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut;

    @Enumerated(EnumType.STRING)
    @Column(name = "pre_contentieux", nullable = false, length = 20)
    private PreContentieux preContentieux;

    @Column(name = "litige_a_declarer", nullable = false)
    @Builder.Default
    private Boolean litigeADeclarer = false;

    @Column(name = "date_ouverture", nullable = false)
    private LocalDate dateOuverture;

    @Column(name = "date_cloture")
    private LocalDate dateCloture;

    @Column(name = "exercice_courant")
    private Integer exerciceCourant;

    @Column(name = "theme_principal", length = 150)
    private String themePrincipal;

    @Column(name = "mots_cles", columnDefinition = "TEXT")
    private String motsCles;

    @Column(name = "objet_litige", nullable = false, columnDefinition = "TEXT")
    private String objetLitige;

    @Column(columnDefinition = "TEXT")
    private String resume;

    @Column(name = "analyse_globale", columnDefinition = "TEXT")
    private String analyseGlobale;

    @Column(name = "commentaire_general", columnDefinition = "TEXT")
    private String commentaireGeneral;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "createur_id", nullable = false)
    private Utilisateur createur;

    // ── Relations ──────────────────────────────────────────────
    @OneToOne(mappedBy = "litige", cascade = CascadeType.ALL, orphanRemoval = true)
    private LitigeParties parties;

    @OneToOne(mappedBy = "litige", cascade = CascadeType.ALL, orphanRemoval = true)
    private LitigeDecision decision;

    @OneToOne(mappedBy = "litige", cascade = CascadeType.ALL, orphanRemoval = true)
    private LitigeProcedure procedure;

    @OneToOne(mappedBy = "litige", cascade = CascadeType.ALL, orphanRemoval = true)
    private LitigePretentions pretentions;

    @OneToMany(mappedBy = "litige", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LitigeAudience> audiences = new ArrayList<>();

    @OneToMany(mappedBy = "litige", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LitigeFichier> fichiers = new ArrayList<>();

    @OneToMany(mappedBy = "litige", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LitigeEvenement> evenements = new ArrayList<>();

    @OneToMany(mappedBy = "litige", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LitigeCommentaire> commentaires = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}