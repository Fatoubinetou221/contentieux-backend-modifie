package com.example.contentieux.entity;

import com.example.contentieux.entity.enums.TypeAudience;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "litiges_audiences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LitigeAudience {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "litige_id", nullable = false)
    private Litige litige;

    @Column(name = "date_audience")
    private LocalDate dateAudience;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_audience", length = 40)
    private TypeAudience typeAudience;

    @Column(name = "lieu_audience", length = 255)
    private String lieuAudience;

    @Column(name = "note_audience", columnDefinition = "TEXT")
    private String noteAudience;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}