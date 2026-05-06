package com.example.contentieux.repository;

import com.example.contentieux.entity.LitigeEvenement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LitigeEvenementRepository extends JpaRepository<LitigeEvenement, Long> {

    List<LitigeEvenement> findByLitigeIdOrderByCreatedAtDesc(Long litigeId);
}
