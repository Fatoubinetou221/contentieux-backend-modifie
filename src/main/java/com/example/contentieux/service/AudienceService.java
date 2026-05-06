package com.example.contentieux.service;

import com.example.contentieux.dto.AudienceResponse;
import com.example.contentieux.entity.LitigeAudience;
import com.example.contentieux.entity.Utilisateur;
import com.example.contentieux.entity.enums.Fonction;
import com.example.contentieux.entity.enums.Role;
import com.example.contentieux.repository.LitigeAudienceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AudienceService {

    private final LitigeAudienceRepository audienceRepository;
    private final UtilisateurService utilisateurService;

    // ── Retourne les audiences selon le rôle de l'utilisateur ──
    public List<AudienceResponse> getAudiencesPourUtilisateur(String email) {
        Utilisateur user    = (Utilisateur) utilisateurService.loadUserByUsername(email);
        LocalDate   today   = LocalDate.now();

        List<LitigeAudience> audiences;

        // ADMIN ou CHEF_DEPARTEMENT → toutes les audiences
        if (user.getRole() == Role.ADMIN
                || user.getFonction() == Fonction.CHEF_DEPARTEMENT) {
            audiences = audienceRepository.findAllAVenir(today);
        }
        // CHEF_SERVICE → audiences de son service
        else if (user.getFonction() == Fonction.CHEF_SERVICE && user.getService() != null) {
            audiences = audienceRepository.findByService(user.getService(), today);
        }
        // AGENT / JURISTE → uniquement ses propres audiences
        else {
            audiences = audienceRepository.findByCreateur(user.getId(), today);
        }

        return audiences.stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    // ── Audiences passées (pour historique) ───────────────────
    public List<AudienceResponse> getAudiencesPassees(String email) {
        Utilisateur user = (Utilisateur) utilisateurService.loadUserByUsername(email);
        return audienceRepository.findPasseesByCreateur(user.getId(), LocalDate.now())
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ── Mapper entité → DTO ───────────────────────────────────
    private AudienceResponse toResponse(LitigeAudience a) {
        var litige   = a.getLitige();
        var createur = litige.getCreateur();
        var parties  = litige.getParties();

        return AudienceResponse.builder()
            .id(a.getId())
            .dateAudience(a.getDateAudience())
            .typeAudience(a.getTypeAudience() != null ? a.getTypeAudience().name() : null)
            .lieuAudience(a.getLieuAudience())
            .noteAudience(a.getNoteAudience())
            .litigeId(litige.getId())
            .litigeReference(litige.getReference())
            .litigeNomAffaire(litige.getNomAffaire())
            .litigeStatut(litige.getStatut().name())
            .partiesAdverses(parties != null ? parties.getPartiesAdverses() : null)
            .createurId(createur.getId())
            .createurNom(createur.getNom())
            .createurPrenom(createur.getPrenom())
            .createurService(createur.getService() != null ? createur.getService().name() : null)
            .createurFonction(createur.getFonction() != null ? createur.getFonction().name() : null)
            .createdAt(a.getCreatedAt())
            .build();
    }
}