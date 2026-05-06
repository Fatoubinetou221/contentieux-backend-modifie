package com.example.contentieux.mapper;

import com.example.contentieux.dto.LitigeResponse;
import com.example.contentieux.entity.*;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class LitigeMapper {

    public LitigeResponse toResponse(Litige litige) {
        return LitigeResponse.builder()
            .id(litige.getId())
            .reference(litige.getReference())
            .nomAffaire(litige.getNomAffaire())
            .statut(litige.getStatut() != null ? litige.getStatut().name() : null)
            .preContentieux(litige.getPreContentieux() != null ? litige.getPreContentieux().name() : null)
            .litigeADeclarer(litige.getLitigeADeclarer())
            .dateOuverture(litige.getDateOuverture())
            .dateCloture(litige.getDateCloture())
            .exerciceCourant(litige.getExerciceCourant())
            .themePrincipal(litige.getThemePrincipal())
            .motsCles(litige.getMotsCles())
            .objetLitige(litige.getObjetLitige())
            .resume(litige.getResume())
            .analyseGlobale(litige.getAnalyseGlobale())
            .commentaireGeneral(litige.getCommentaireGeneral())
            .createdAt(litige.getCreatedAt())
            .updatedAt(litige.getUpdatedAt())
            .createur(mapCreateur(litige.getCreateur()))
            .parties(mapParties(litige.getParties()))
            .decision(mapDecision(litige.getDecision()))
            .procedure(mapProcedure(litige.getProcedure()))
            .fichiers(mapFichiers(litige.getFichiers()))
            .build();
    }

    private LitigeResponse.CreateurInfo mapCreateur(Utilisateur utilisateur) {
        if (utilisateur == null) return null;
        return LitigeResponse.CreateurInfo.builder()
            .id(utilisateur.getId())
            .nom(utilisateur.getNom())
            .prenom(utilisateur.getPrenom())
            .email(utilisateur.getEmail())
            .build();
    }

    private LitigeResponse.PartiesInfo mapParties(LitigeParties parties) {
        if (parties == null) return null;
        return LitigeResponse.PartiesInfo.builder()
            .societeGroupe(parties.getSocieteGroupe())
            .autresSocietes(parties.getAutresSocietes())
            .clientInterne(parties.getClientInterne())
            .positionOrange(parties.getPositionOrange() != null ? parties.getPositionOrange().name() : null)
            .partiesAdverses(parties.getPartiesAdverses())
            .autresIntervenants(parties.getAutresIntervenants())
            .build();
    }

    private LitigeResponse.DecisionInfo mapDecision(LitigeDecision decision) {
        if (decision == null) return null;
        return LitigeResponse.DecisionInfo.builder()
            .resultatDecision(decision.getResultatDecision() != null ? decision.getResultatDecision().name() : null)
            .decisionDefinitive(decision.getDecisionDefinitive() != null ? decision.getDecisionDefinitive().name() : null)
            .resumeDecision(decision.getResumeDecision())
            .dateDecision(decision.getDateDecision())
            .build();
    }

    private LitigeResponse.ProcedureInfo mapProcedure(LitigeProcedure procedure) {
        if (procedure == null) return null;
        return LitigeResponse.ProcedureInfo.builder()
            .droitApplicable(procedure.getDroitApplicable())
            .litigeAProvisionner(procedure.getLitigeAProvisionner())
            .montantProvision(procedure.getMontantProvision())
            .devise(procedure.getDevise())
            .build();
    }

    private List<LitigeResponse.FichierInfo> mapFichiers(List<LitigeFichier> fichiers) {
        if (fichiers == null || fichiers.isEmpty()) return Collections.emptyList();
        return fichiers.stream()
            .map(f -> LitigeResponse.FichierInfo.builder()
                .id(f.getId())
                .nomOriginal(f.getNomOriginal())
                .categorie(f.getCategorie() != null ? f.getCategorie().name() : null)
                .mimeType(f.getMimeType())
                .tailleOctets(f.getTailleOctets())
                .createdAt(f.getCreatedAt())
                .build())
            .collect(Collectors.toList());
    }
}
