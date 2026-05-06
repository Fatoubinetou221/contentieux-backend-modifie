package com.example.contentieux.repository;

import com.example.contentieux.entity.LitigeAudience;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LitigeAudienceRepository extends JpaRepository<LitigeAudience, Long> {

    // ── Toutes les audiences à partir d'aujourd'hui ───────────
    @Query("""
        SELECT a FROM LitigeAudience a
        JOIN FETCH a.litige l
        JOIN FETCH l.createur c
        WHERE a.dateAudience >= :today
        ORDER BY a.dateAudience ASC
    """)
    List<LitigeAudience> findAllAVenir(@Param("today") LocalDate today);

    // ── Audiences d'un utilisateur spécifique (JURISTE) ───────
    @Query("""
        SELECT a FROM LitigeAudience a
        JOIN FETCH a.litige l
        JOIN FETCH l.createur c
        WHERE c.id = :userId
          AND a.dateAudience >= :today
        ORDER BY a.dateAudience ASC
    """)
    List<LitigeAudience> findByCreateur(
        @Param("userId") Long userId,
        @Param("today")  LocalDate today
    );

    // ── Audiences d'un service (CHEF_SERVICE) ─────────────────
    @Query("""
        SELECT a FROM LitigeAudience a
        JOIN FETCH a.litige l
        JOIN FETCH l.createur c
        WHERE c.service = :service
          AND a.dateAudience >= :today
        ORDER BY a.dateAudience ASC
    """)
    List<LitigeAudience> findByService(
        @Param("service") com.example.contentieux.entity.enums.Service service,
        @Param("today")   LocalDate today
    );

    // ── Audiences passées ─────────────────────────────────────
    @Query("""
        SELECT a FROM LitigeAudience a
        JOIN FETCH a.litige l
        JOIN FETCH l.createur c
        WHERE c.id = :userId
          AND a.dateAudience < :today
        ORDER BY a.dateAudience DESC
    """)
    List<LitigeAudience> findPasseesByCreateur(
        @Param("userId") Long userId,
        @Param("today")  LocalDate today
    );
}