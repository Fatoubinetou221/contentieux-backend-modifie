package com.example.contentieux.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "document_versions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;

    @Column(name = "nom_fichier", nullable = false)
    private String nomFichier;

    @Column(name = "chemin_fichier", nullable = false, length = 500)
    private String cheminFichier;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Column(columnDefinition = "TEXT")
    private String commentaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "diligence_id", nullable = false)
    private Diligence diligence;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modifie_par", nullable = false)
    private Utilisateur modifiePar;
    @Column(name = "contenu_snapshot", columnDefinition = "LONGTEXT")
    private String contenuSnapshot;

    @Column(name = "type_version", length = 50)
    private String typeVersion;

    @PrePersist
    public void prePersist() {
        if (dateModification == null) {
            dateModification = LocalDateTime.now();
        }
    }
    
}
