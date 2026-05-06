package com.example.contentieux.repository;

import com.example.contentieux.entity.DiligenceTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiligenceTemplateRepository extends JpaRepository<DiligenceTemplate, Long> {

    // Trouver par type + nature (auto-complétion)
    Optional<DiligenceTemplate> findByTypeDiligenceAndNatureAndActifTrue(
        String typeDiligence, String nature
    );

    // Tous les templates d'un type
    List<DiligenceTemplate> findByTypeDiligenceAndActifTrue(String typeDiligence);

    // Tous les templates actifs
    List<DiligenceTemplate> findByActifTrue();
}