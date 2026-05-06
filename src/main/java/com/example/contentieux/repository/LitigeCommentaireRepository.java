package com.example.contentieux.repository;

import com.example.contentieux.entity.LitigeCommentaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LitigeCommentaireRepository extends JpaRepository<LitigeCommentaire, Long> {

    List<LitigeCommentaire> findByLitigeIdOrderByCreatedAtDesc(Long litigeId);
}
