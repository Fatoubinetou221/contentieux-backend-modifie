package com.example.contentieux.repository;

import com.example.contentieux.entity.DocumentVersion;
import com.example.contentieux.entity.Diligence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentVersionRepository extends JpaRepository<DocumentVersion, Long> {

    List<DocumentVersion> findByDiligenceOrderByVersionNumberDesc(Diligence diligence);

    Optional<DocumentVersion> findTopByDiligenceOrderByVersionNumberDesc(Diligence diligence);

    List<DocumentVersion> findByDiligenceIdOrderByVersionNumberDesc(Long diligenceId);
}