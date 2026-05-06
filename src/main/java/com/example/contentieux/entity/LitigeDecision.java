package com.example.contentieux.entity;

import com.example.contentieux.entity.enums.DecisionDefinitive;
import com.example.contentieux.entity.enums.ResultatDecision;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "litiges_decisions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LitigeDecision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "litige_id", nullable = false, unique = true)
    private Litige litige;

    @Enumerated(EnumType.STRING)
    @Column(name = "resultat_decision", length = 20)
    private ResultatDecision resultatDecision;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision_definitive", length = 20)
    private DecisionDefinitive decisionDefinitive;

    @Column(name = "resume_decision", columnDefinition = "TEXT")
    private String resumeDecision;

    @Column(name = "date_decision")
    private LocalDate dateDecision;
}
