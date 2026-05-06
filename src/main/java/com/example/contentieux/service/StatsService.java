package com.example.contentieux.service;

import com.example.contentieux.dto.StatsResponse;
import com.example.contentieux.entity.Utilisateur;
import com.example.contentieux.entity.enums.Fonction;
import com.example.contentieux.entity.enums.Role;
import com.example.contentieux.repository.LitigeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final LitigeRepository   litigeRepository;
    private final UtilisateurService  utilisateurService;

    // ── Dashboard selon le rôle ───────────────────────────────
    public StatsResponse getDashboard(String emailConnecte) {
        Utilisateur user  = (Utilisateur) utilisateurService.loadUserByUsername(emailConnecte);
        LocalDate   now   = LocalDate.now();

        // ADMIN ou CHEF_DEPARTEMENT → stats globales
        if (user.getRole() == Role.ADMIN
                || user.getFonction() == Fonction.CHEF_DEPARTEMENT) {
            return buildGlobal(now);
        }

        // CHEF_SERVICE → stats de son service
        if (user.getFonction() == Fonction.CHEF_SERVICE && user.getService() != null) {
            return buildParService(user.getService(), now);
        }

        // AGENT → stats personnelles
        return buildPersonnel(user.getId(), now);
    }

    // ── Stats globales ────────────────────────────────────────
    private StatsResponse buildGlobal(LocalDate now) {
        return StatsResponse.builder()
            .totalLitiges(litigeRepository.count())
            .litigesAProvisionner(litigeRepository.countAProvisionner())
            .montantTotalProvision(litigeRepository.totalMontantProvision())
            .litigesOuvertsMoisActuel(litigeRepository.countOuvertsMoisAnnee(now.getYear(), now.getMonthValue()))
            .parStatut(toStatItems(litigeRepository.countByStatut()))
            .parResultat(toStatItems(litigeRepository.countByResultatDecision()))
            .parPositionOrange(toStatItems(litigeRepository.countByPositionOrange()))
            .parExercice(toStatItems(litigeRepository.countByExercice()))
            .build();
    }

    // ── Stats par service ─────────────────────────────────────
    private StatsResponse buildParService(com.example.contentieux.entity.enums.Service service, LocalDate now) {
        return StatsResponse.builder()
            .totalLitiges(litigeRepository.searchByService(service, null, null, null,
                org.springframework.data.domain.PageRequest.of(0, 1)).getTotalElements())
            .litigesAProvisionner(litigeRepository.countAProvisionnerByService(service))
            .montantTotalProvision(litigeRepository.totalMontantProvisionByService(service))
            .litigesOuvertsMoisActuel(litigeRepository.countOuvertsMoisAnneeByService(service, now.getYear(), now.getMonthValue()))
            .parStatut(toStatItems(litigeRepository.countByStatutAndService(service)))
            .parResultat(toStatItems(litigeRepository.countByResultatDecisionAndService(service)))
            .parPositionOrange(List.of())
            .parExercice(List.of())
            .build();
    }

    // ── Stats personnelles ────────────────────────────────────
    private StatsResponse buildPersonnel(Long userId, LocalDate now) {
        return StatsResponse.builder()
            .totalLitiges(litigeRepository.searchByCreateur(userId, null, null, null,
                org.springframework.data.domain.PageRequest.of(0, 1)).getTotalElements())
            .litigesAProvisionner(litigeRepository.countAProvisionnerByUser(userId))
            .montantTotalProvision(litigeRepository.totalMontantProvisionByUser(userId))
            .litigesOuvertsMoisActuel(litigeRepository.countOuvertsMoisAnneeByUser(userId, now.getYear(), now.getMonthValue()))
            .parStatut(toStatItems(litigeRepository.countByStatutAndUser(userId)))
            .parResultat(toStatItems(litigeRepository.countByResultatDecisionAndUser(userId)))
            .parPositionOrange(List.of())
            .parExercice(List.of())
            .build();
    }

    private List<StatsResponse.StatItem> toStatItems(List<Object[]> rows) {
        return rows.stream()
            .filter(r -> r[0] != null)
            .map(r -> StatsResponse.StatItem.builder()
                .label(r[0].toString())
                .count(((Number) r[1]).longValue())
                .build())
            .collect(Collectors.toList());
    }
}