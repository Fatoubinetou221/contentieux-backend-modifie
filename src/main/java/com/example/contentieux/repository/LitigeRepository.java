package com.example.contentieux.repository;

import com.example.contentieux.entity.Litige;
import com.example.contentieux.entity.enums.PreContentieux;
import com.example.contentieux.entity.enums.Service;
import com.example.contentieux.entity.enums.Statut;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface LitigeRepository extends JpaRepository<Litige, Long> {

    boolean existsByReference(String reference);

    // ── ADMIN : tous les litiges ──────────────────────────────
    @Query("""
        SELECT l FROM Litige l
        WHERE (:statut         IS NULL OR l.statut         = :statut)
          AND (:preContentieux IS NULL OR l.preContentieux = :preContentieux)
          AND (:keyword IS NULL
               OR LOWER(l.nomAffaire)  LIKE LOWER(CONCAT('%',:keyword,'%'))
               OR LOWER(l.reference)   LIKE LOWER(CONCAT('%',:keyword,'%'))
               OR LOWER(l.objetLitige) LIKE LOWER(CONCAT('%',:keyword,'%')))
        ORDER BY l.createdAt DESC
    """)
    Page<Litige> search(
        @Param("statut")         Statut statut,
        @Param("preContentieux") PreContentieux preContentieux,
        @Param("keyword")        String keyword,
        Pageable pageable
    );

    // ── CHEF_SERVICE : litiges de son service ─────────────────
    @Query("""
        SELECT l FROM Litige l
        WHERE l.createur.service = :service
          AND (:statut         IS NULL OR l.statut         = :statut)
          AND (:preContentieux IS NULL OR l.preContentieux = :preContentieux)
          AND (:keyword IS NULL
               OR LOWER(l.nomAffaire)  LIKE LOWER(CONCAT('%',:keyword,'%'))
               OR LOWER(l.reference)   LIKE LOWER(CONCAT('%',:keyword,'%'))
               OR LOWER(l.objetLitige) LIKE LOWER(CONCAT('%',:keyword,'%')))
        ORDER BY l.createdAt DESC
    """)
    Page<Litige> searchByService(
        @Param("service")        Service service,
        @Param("statut")         Statut statut,
        @Param("preContentieux") PreContentieux preContentieux,
        @Param("keyword")        String keyword,
        Pageable pageable
    );

    // ── AGENT : ses propres litiges ───────────────────────────
    @Query("""
        SELECT l FROM Litige l
        WHERE l.createur.id = :createurId
          AND (:statut         IS NULL OR l.statut         = :statut)
          AND (:preContentieux IS NULL OR l.preContentieux = :preContentieux)
          AND (:keyword IS NULL
               OR LOWER(l.nomAffaire)  LIKE LOWER(CONCAT('%',:keyword,'%'))
               OR LOWER(l.reference)   LIKE LOWER(CONCAT('%',:keyword,'%'))
               OR LOWER(l.objetLitige) LIKE LOWER(CONCAT('%',:keyword,'%')))
        ORDER BY l.createdAt DESC
    """)
    Page<Litige> searchByCreateur(
        @Param("createurId")     Long createurId,
        @Param("statut")         Statut statut,
        @Param("preContentieux") PreContentieux preContentieux,
        @Param("keyword")        String keyword,
        Pageable pageable
    );

    // ══ STATS GLOBALES (ADMIN) ═══════════════════════════════

    @Query("SELECT l.statut, COUNT(l) FROM Litige l GROUP BY l.statut")
    List<Object[]> countByStatut();

    @Query("SELECT l.exerciceCourant, COUNT(l) FROM Litige l WHERE l.exerciceCourant IS NOT NULL GROUP BY l.exerciceCourant ORDER BY l.exerciceCourant")
    List<Object[]> countByExercice();

    @Query("SELECT d.resultatDecision, COUNT(d) FROM LitigeDecision d WHERE d.resultatDecision IS NOT NULL GROUP BY d.resultatDecision")
    List<Object[]> countByResultatDecision();

    @Query("SELECT p.positionOrange, COUNT(p) FROM LitigeParties p GROUP BY p.positionOrange")
    List<Object[]> countByPositionOrange();

    @Query("SELECT COUNT(p) FROM LitigeProcedure p WHERE p.litigeAProvisionner = true")
    Long countAProvisionner();

    @Query("SELECT COALESCE(SUM(p.montantProvision), 0) FROM LitigeProcedure p WHERE p.litigeAProvisionner = true")
    BigDecimal totalMontantProvision();

    @Query("SELECT COUNT(l) FROM Litige l WHERE YEAR(l.dateOuverture) = :year AND MONTH(l.dateOuverture) = :month")
    Long countOuvertsMoisAnnee(@Param("year") int year, @Param("month") int month);

    // ══ STATS PAR SERVICE (CHEF_SERVICE) ════════════════════

    @Query("SELECT l.statut, COUNT(l) FROM Litige l WHERE l.createur.service = :service GROUP BY l.statut")
    List<Object[]> countByStatutAndService(@Param("service") Service service);

    @Query("SELECT COUNT(p) FROM LitigeProcedure p WHERE p.litigeAProvisionner = true AND p.litige.createur.service = :service")
    Long countAProvisionnerByService(@Param("service") Service service);

    @Query("SELECT COALESCE(SUM(p.montantProvision), 0) FROM LitigeProcedure p WHERE p.litigeAProvisionner = true AND p.litige.createur.service = :service")
    BigDecimal totalMontantProvisionByService(@Param("service") Service service);

    @Query("SELECT COUNT(l) FROM Litige l WHERE l.createur.service = :service AND YEAR(l.dateOuverture) = :year AND MONTH(l.dateOuverture) = :month")
    Long countOuvertsMoisAnneeByService(@Param("service") Service service, @Param("year") int year, @Param("month") int month);

    @Query("SELECT d.resultatDecision, COUNT(d) FROM LitigeDecision d WHERE d.resultatDecision IS NOT NULL AND d.litige.createur.service = :service GROUP BY d.resultatDecision")
    List<Object[]> countByResultatDecisionAndService(@Param("service") Service service);

    // ══ STATS PERSONNELLES (AGENT) ═══════════════════════════

    @Query("SELECT l.statut, COUNT(l) FROM Litige l WHERE l.createur.id = :userId GROUP BY l.statut")
    List<Object[]> countByStatutAndUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(p) FROM LitigeProcedure p WHERE p.litigeAProvisionner = true AND p.litige.createur.id = :userId")
    Long countAProvisionnerByUser(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(p.montantProvision), 0) FROM LitigeProcedure p WHERE p.litigeAProvisionner = true AND p.litige.createur.id = :userId")
    BigDecimal totalMontantProvisionByUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(l) FROM Litige l WHERE l.createur.id = :userId AND YEAR(l.dateOuverture) = :year AND MONTH(l.dateOuverture) = :month")
    Long countOuvertsMoisAnneeByUser(@Param("userId") Long userId, @Param("year") int year, @Param("month") int month);

    @Query("SELECT d.resultatDecision, COUNT(d) FROM LitigeDecision d WHERE d.resultatDecision IS NOT NULL AND d.litige.createur.id = :userId GROUP BY d.resultatDecision")
    List<Object[]> countByResultatDecisionAndUser(@Param("userId") Long userId);
}