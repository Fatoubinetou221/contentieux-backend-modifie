package com.example.contentieux.repository;

import com.example.contentieux.entity.Utilisateur;
import com.example.contentieux.entity.enums.Service;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Utilisateur> findByService(Service service);

    List<Utilisateur> findByActifTrue();
}