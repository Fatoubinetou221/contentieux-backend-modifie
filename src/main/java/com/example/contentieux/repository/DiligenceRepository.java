package com.example.contentieux.repository;

import com.example.contentieux.entity.Diligence;
import com.example.contentieux.entity.enums.Service;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiligenceRepository extends JpaRepository<Diligence, Long> {

    boolean existsByReference(String reference);

    // ADMIN → toutes
    @Query("SELECT d FROM Diligence d ORDER BY d.dateDiligence DESC")
    List<Diligence> findAllOrderByDate();

    // CHEF_SERVICE → son service
    @Query("SELECT d FROM Diligence d WHERE d.createur.service = :service ORDER BY d.dateDiligence DESC")
    List<Diligence> findByService(@Param("service") Service service);

    // AGENT → les siennes
    List<Diligence> findByCreateurIdOrderByDateDiligenceDesc(Long createurId);

    // Historique passées
    @Query("SELECT d FROM Diligence d WHERE d.createur.id = :userId AND d.statut = 'Termine' ORDER BY d.dateDiligence DESC")
    List<Diligence> findHistoriqueByUser(@Param("userId") Long userId);
}