package com.example.contentieux.service;

import com.example.contentieux.dto.LitigeRequest;
import com.example.contentieux.entity.*;
import com.example.contentieux.entity.enums.Fonction;
import com.example.contentieux.entity.enums.PreContentieux;
import com.example.contentieux.entity.enums.Role;
import com.example.contentieux.entity.enums.Statut;
import com.example.contentieux.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LitigeService {

    private final LitigeRepository             litigeRepository;
    private final LitigeCommentaireRepository  commentaireRepository;
    private final LitigeEvenementRepository    evenementRepository;
    private final UtilisateurService           utilisateurService;

    // ── RECHERCHE selon le rôle ───────────────────────────────
    public Page<Litige> rechercher(
            Statut statut, PreContentieux pre,
            String keyword, int page, int size,
            String emailConnecte) {

        Utilisateur user = (Utilisateur) utilisateurService.loadUserByUsername(emailConnecte);
        PageRequest pageable = PageRequest.of(page, size);

        // ADMIN ou CHEF_DEPARTEMENT → tout voir
        if (user.getRole() == Role.ADMIN
                || user.getFonction() == Fonction.CHEF_DEPARTEMENT) {
            return litigeRepository.search(statut, pre, keyword, pageable);
        }

        // CHEF_SERVICE → son service
        if (user.getFonction() == Fonction.CHEF_SERVICE && user.getService() != null) {
            return litigeRepository.searchByService(user.getService(), statut, pre, keyword, pageable);
        }

        // AGENT → ses propres litiges
        return litigeRepository.searchByCreateur(user.getId(), statut, pre, keyword, pageable);
    }

    // ── CREATE ────────────────────────────────────────────────
    @Transactional
    public Litige creer(LitigeRequest request, String emailCreateur) {
        if (litigeRepository.existsByReference(request.getReference())) {
            throw new IllegalArgumentException("Référence déjà existante : " + request.getReference());
        }
        Utilisateur createur = (Utilisateur) utilisateurService.loadUserByUsername(emailCreateur);
        Litige litige = new Litige();
        litige.setCreateur(createur);
        appliquerRequest(litige, request);
        litige = litigeRepository.save(litige);
        journaliser(litige, "CREATION", "Litige créé : " + litige.getReference(), createur);
        return litige;
    }

    // ── READ ──────────────────────────────────────────────────
    @SuppressWarnings("null")
    public Litige findById(Long id) {
        return litigeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Litige introuvable : " + id));
    }

    // ── UPDATE ────────────────────────────────────────────────
    @Transactional
    public Litige modifier(Long id, LitigeRequest request, String emailModificateur) {
        Litige litige = findById(id);
        Utilisateur auteur = (Utilisateur) utilisateurService.loadUserByUsername(emailModificateur);
        Statut ancienStatut = litige.getStatut();
        appliquerRequest(litige, request);
        litige = litigeRepository.save(litige);
        if (!ancienStatut.equals(litige.getStatut())) {
            journaliser(litige, "STATUT_CHANGE",
                "Statut : " + ancienStatut + " → " + litige.getStatut(), auteur);
        } else {
            journaliser(litige, "MODIFICATION", "Litige mis à jour", auteur);
        }
        return litige;
    }

    // ── DELETE ────────────────────────────────────────────────
    @Transactional
    @SuppressWarnings("null")
    public void supprimer(Long id) {
        if (!litigeRepository.existsById(id)) {
            throw new IllegalArgumentException("Litige introuvable : " + id);
        }
        litigeRepository.deleteById(id);
    }

    // ── COMMENTAIRES ──────────────────────────────────────────
    @Transactional
    @SuppressWarnings("null")
    public LitigeCommentaire ajouterCommentaire(Long litigeId, String contenu, String email) {
        Litige litige      = findById(litigeId);
        Utilisateur auteur = (Utilisateur) utilisateurService.loadUserByUsername(email);
        LitigeCommentaire c = LitigeCommentaire.builder()
            .litige(litige).auteur(auteur).contenu(contenu).build();
        return commentaireRepository.save(c);
    }

    public List<LitigeCommentaire> getCommentaires(Long litigeId) {
        return commentaireRepository.findByLitigeIdOrderByCreatedAtDesc(litigeId);
    }

    public List<LitigeEvenement> getEvenements(Long litigeId) {
        return evenementRepository.findByLitigeIdOrderByCreatedAtDesc(litigeId);
    }

    // ── HELPER : applique le DTO sur l'entité ─────────────────
    private void appliquerRequest(Litige litige, LitigeRequest request) {
        litige.setReference(request.getReference());
        litige.setNomAffaire(request.getNomAffaire());
        litige.setStatut(request.getStatut());
        litige.setPreContentieux(request.getPreContentieux());
        litige.setLitigeADeclarer(request.getLitigeADeclarer() != null && request.getLitigeADeclarer());
        litige.setDateOuverture(request.getDateOuverture());
        litige.setDateCloture(request.getDateCloture());
        litige.setExerciceCourant(request.getExerciceCourant());
        litige.setThemePrincipal(request.getThemePrincipal());
        litige.setMotsCles(request.getMotsCles());
        litige.setObjetLitige(request.getObjetLitige());
        litige.setResume(request.getResume());
        litige.setAnalyseGlobale(request.getAnalyseGlobale());
        litige.setCommentaireGeneral(request.getCommentaireGeneral());

        if (request.getParties() != null) {
            LitigeParties parties = litige.getParties() != null ? litige.getParties() : new LitigeParties();
            parties.setLitige(litige);
            parties.setSocieteGroupe(request.getParties().getSocieteGroupe());
            parties.setAutresSocietes(request.getParties().getAutresSocietes());
            parties.setClientInterne(request.getParties().getClientInterne());
            parties.setPositionOrange(request.getParties().getPositionOrange());
            parties.setPartiesAdverses(request.getParties().getPartiesAdverses());
            parties.setAutresIntervenants(request.getParties().getAutresIntervenants());
            litige.setParties(parties);
        }

        if (request.getDecision() != null) {
            LitigeDecision decision = litige.getDecision() != null ? litige.getDecision() : new LitigeDecision();
            decision.setLitige(litige);
            decision.setResultatDecision(request.getDecision().getResultatDecision());
            decision.setDecisionDefinitive(request.getDecision().getDecisionDefinitive());
            decision.setResumeDecision(request.getDecision().getResumeDecision());
            decision.setDateDecision(request.getDecision().getDateDecision());
            litige.setDecision(decision);
        }

        if (request.getProcedure() != null) {
            LitigeProcedure procedure = litige.getProcedure() != null ? litige.getProcedure() : new LitigeProcedure();
            procedure.setLitige(litige);
            procedure.setDroitApplicable(request.getProcedure().getDroitApplicable());
            procedure.setLitigeAProvisionner(
                request.getProcedure().getLitigeAProvisionner() != null && request.getProcedure().getLitigeAProvisionner()
            );
            procedure.setMontantProvision(request.getProcedure().getMontantProvision());
            procedure.setDevise(request.getProcedure().getDevise() != null ? request.getProcedure().getDevise() : "XOF");
            litige.setProcedure(procedure);
        }
    }

    private void journaliser(Litige litige, String type, String description, Utilisateur auteur) {
        LitigeEvenement e = LitigeEvenement.builder()
            .litige(litige).typeEvenement(type).description(description).auteur(auteur).build();
       
        evenementRepository.save(e);
    }
}