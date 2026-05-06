package com.example.contentieux.entity;

import com.example.contentieux.entity.enums.Condamnation;
import com.example.contentieux.entity.enums.PositionOrange;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "litiges_parties")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LitigeParties {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "litige_id", nullable = false, unique = true)
    private Litige litige;

    @Column(name = "societe_groupe", length = 150)
    private String societeGroupe;

    @Column(name = "autres_societes", columnDefinition = "TEXT")
    private String autresSocietes;

    @Column(name = "client_interne", length = 150)
    private String clientInterne;

    @Enumerated(EnumType.STRING)
    @Column(name = "position_orange", nullable = false, length = 20)
    private PositionOrange positionOrange;

    @Column(name = "parties_adverses", nullable = false, columnDefinition = "TEXT")
    private String partiesAdverses;

    @Column(name = "autres_intervenants", columnDefinition = "TEXT")
    private String autresIntervenants;

    // ── Montants ──────────────────────────────────────────────
    @Column(name = "montant_enjeux", precision = 15, scale = 2)
    private BigDecimal montantEnjeux;

    @Column(name = "montant_reclame", precision = 15, scale = 2)
    private BigDecimal montantReclame;

    // ── Condamnation ──────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(name = "condamnation", length = 20)
    private Condamnation condamnation;
}