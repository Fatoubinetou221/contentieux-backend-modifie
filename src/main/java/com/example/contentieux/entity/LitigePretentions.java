package com.example.contentieux.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "litiges_pretentions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LitigePretentions {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "litige_id", nullable = false, unique = true)
    private Litige litige;

    // ── Prétentions du concluant (Sonatel) ────────────────────
    @Column(name = "pretentions_concludant", columnDefinition = "TEXT")
    private String pretentionsConcludant;

    @Column(name = "somme_concludant", precision = 15, scale = 2)
    private BigDecimal sommeConcludant;

    // ── Prétentions de la partie adverse ──────────────────────
    @Column(name = "pretentions_adverses", columnDefinition = "TEXT")
    private String pretentionsAdverses;

    @Column(name = "somme_adverses", precision = 15, scale = 2)
    private BigDecimal sommeAdverses;

    // ── Enjeux stratégiques ───────────────────────────────────
    @Column(name = "enjeux_strategiques", columnDefinition = "TEXT")
    private String enjeuxStrategiques;

    @Column(name = "somme_enjeux", precision = 15, scale = 2)
    private BigDecimal sommeEnjeux;

    // ── Probabilité de succès (0-100) ─────────────────────────
    @Column(name = "probabilite_succes")
    @Builder.Default
    private Integer probabiliteSucces = 50;
}