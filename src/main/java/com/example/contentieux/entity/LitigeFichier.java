package com.example.contentieux.entity;

import com.example.contentieux.entity.enums.CategorieFichier;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "litiges_fichiers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LitigeFichier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "litige_id", nullable = false)
    private Litige litige;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private CategorieFichier categorie = CategorieFichier.Autre;

    @Column(name = "nom_original", nullable = false)
    private String nomOriginal;

    @Column(name = "chemin_stockage", nullable = false, length = 500)
    private String cheminStockage;

    @Column(name = "mime_type", length = 100)
    private String mimeType;

    @Column(name = "taille_octets")
    private Long tailleOctets;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploade_par", nullable = false)
    private Utilisateur uploadePar;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
