package com.example.contentieux.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "diligence_templates")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DiligenceTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_diligence", nullable = false, length = 30)
    private String typeDiligence;

    @Column(nullable = false, length = 100)
    private String nature;

    @Column(name = "nom_template", nullable = false)
    private String nomTemplate;

    @Column(name = "titre_defaut", nullable = false)
    private String titreDefaut;

    @Column(name = "objet_defaut", nullable = false, columnDefinition = "TEXT")
    private String objetDefaut;

    @Column(name = "situation_defaut", columnDefinition = "TEXT")
    private String situationDefaut;

    // JSON : liste de {titre, contenu}
    @Column(nullable = false, columnDefinition = "JSON")
    private String sections;

    // JSON : liste des noms de variables
    @Column(nullable = false, columnDefinition = "JSON")
    private String variables;

    @Column(nullable = false)
    @Builder.Default
    private Boolean actif = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() { createdAt = LocalDateTime.now(); }
}