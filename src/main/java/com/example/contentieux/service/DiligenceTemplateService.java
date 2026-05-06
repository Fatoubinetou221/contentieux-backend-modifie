package com.example.contentieux.service;

import com.example.contentieux.entity.DiligenceTemplate;
import com.example.contentieux.entity.Utilisateur;
import com.example.contentieux.repository.DiligenceTemplateRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiligenceTemplateService {

    private final DiligenceTemplateRepository templateRepository;
    private final ObjectMapper objectMapper;

    // ── DTO interne ───────────────────────────────────────────
    public record TemplateSection(String titre, String contenu) {}

    public record TemplateApplique(
        String  typeDiligence,
        String  nature,
        String  nomTemplate,
        String  titreDefaut,
        String  objetDefaut,
        String  situationDefaut,
        List<TemplateSection> sections,
        List<String> variables
    ) {}

    // ── Récupérer tous les templates (pour le frontend) ───────
    public List<Map<String, String>> getTousTemplates() {
        return templateRepository.findByActifTrue().stream()
            .map(t -> Map.of(
                "id",             t.getId().toString(),
                "typeDiligence",  t.getTypeDiligence(),
                "nature",         t.getNature(),
                "nomTemplate",    t.getNomTemplate()
            ))
            .toList();
    }

    // ── Auto-complétion : type + nature → template ────────────
    public Optional<TemplateApplique> getTemplate(String typeDiligence, String nature) {
        return templateRepository
            .findByTypeDiligenceAndNatureAndActifTrue(typeDiligence, nature)
            .map(this::toApplique);
    }

    // ── Substitution des variables dans le texte ──────────────
    public String substituer(String texte, Map<String, String> variables) {
        if (texte == null) return "";
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            String val = entry.getValue() != null ? entry.getValue() : "";
            texte = texte.replace("{{" + entry.getKey() + "}}", val);
        }
        return texte;
    }

    // ── Construire les variables depuis les données dispo ─────
    public Map<String, String> buildVariables(
            String client, String objet, String situation,
            String nature, String imputation, String reference,
            LocalDate dateDiligence, Utilisateur createur) {

        Map<String, String> vars = new HashMap<>();

        // Variables de base toujours disponibles
        vars.put("client",          client        != null ? client        : "");
        vars.put("objet_litige",    objet         != null ? objet         : "");
        vars.put("situation",       situation     != null ? situation     : "");
        vars.put("nature_litige",   nature        != null ? nature        : "");
        vars.put("imputation",      imputation    != null ? imputation    : "");
        vars.put("reference_litige", reference   != null ? reference     : "");

        if (dateDiligence != null) {
            vars.put("date_diligence",
                dateDiligence.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }

        if (createur != null) {
            vars.put("createur_nom",      createur.getNom());
            vars.put("createur_prenom",   createur.getPrenom());
            vars.put("createur_fonction", createur.getFonction() != null
                ? createur.getFonction().name().replace("_", " ") : "");
        }

        // Constantes Sonatel
        vars.put("capital", "101 467 600 000");

        return vars;
    }

    // ── Natures disponibles par type ──────────────────────────
    public List<String> getNaturesParType(String typeDiligence) {
        return templateRepository.findByTypeDiligenceAndActifTrue(typeDiligence)
            .stream().map(DiligenceTemplate::getNature).toList();
    }

    // ── Conversion entité → DTO ───────────────────────────────
    private TemplateApplique toApplique(DiligenceTemplate t) {
        List<TemplateSection> sections = new ArrayList<>();
        try {
            List<Map<String, String>> raw = objectMapper.readValue(
                t.getSections(), new TypeReference<>() {});
            sections = raw.stream()
                .map(m -> new TemplateSection(m.get("titre"), m.get("contenu")))
                .toList();
        } catch (Exception e) {
            log.warn("Erreur parsing sections template {}", t.getId());
        }

        List<String> variables = new ArrayList<>();
        try {
            variables = objectMapper.readValue(t.getVariables(), new TypeReference<>() {});
        } catch (Exception e) {
            log.warn("Erreur parsing variables template {}", t.getId());
        }

        return new TemplateApplique(
            t.getTypeDiligence(), t.getNature(), t.getNomTemplate(),
            t.getTitreDefaut(), t.getObjetDefaut(), t.getSituationDefaut(),
            sections, variables
        );
    }
}