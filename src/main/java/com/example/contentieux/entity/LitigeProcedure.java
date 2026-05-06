package com.example.contentieux.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "litiges_procedure")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LitigeProcedure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "litige_id", nullable = false, unique = true)
    private Litige litige;

    @Column(name = "droit_applicable")
    private String droitApplicable;

    @Column(name = "litige_a_provisionner", nullable = false)
    @Builder.Default
    private Boolean litigeAProvisionner = false;

    @Column(name = "montant_provision", precision = 15, scale = 2)
    private BigDecimal montantProvision;

    @Column(length = 3)
    @Builder.Default
    private String devise = "EUR";
}
