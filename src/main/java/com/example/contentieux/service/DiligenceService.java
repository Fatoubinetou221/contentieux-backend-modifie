package com.example.contentieux.service;

import com.example.contentieux.dto.DiligenceRequest;
import com.example.contentieux.dto.DiligenceResponse;
import com.example.contentieux.entity.Diligence;
import com.example.contentieux.entity.Utilisateur;
import com.example.contentieux.entity.enums.Fonction;
import com.example.contentieux.entity.enums.Role;
import com.example.contentieux.entity.enums.StatutDiligence;
import com.example.contentieux.repository.DiligenceRepository;
import com.example.contentieux.repository.LitigeRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageMar;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;



import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DiligenceService {

    private final DiligenceRepository      diligenceRepository;
    private final LitigeRepository         litigeRepository;
    private final UtilisateurService       utilisateurService;
    private final DiligenceTemplateService templateService;
    private final DocumentVersionService documentVersionService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    // ── Liste selon le rôle ───────────────────────────────────
    public List<DiligenceResponse> getMesDiligences(String email) {
        Utilisateur user = (Utilisateur) utilisateurService.loadUserByUsername(email);
        List<Diligence> list;
        if (user.getRole() == Role.ADMIN || user.getFonction() == Fonction.CHEF_DEPARTEMENT)
            list = diligenceRepository.findAllOrderByDate();
        else if (user.getFonction() == Fonction.CHEF_SERVICE && user.getService() != null)
            list = diligenceRepository.findByService(user.getService());
        else
            list = diligenceRepository.findByCreateurIdOrderByDateDiligenceDesc(user.getId());
        return list.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<DiligenceResponse> getHistorique(String email) {
        Utilisateur user = (Utilisateur) utilisateurService.loadUserByUsername(email);
        return diligenceRepository.findHistoriqueByUser(user.getId())
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public DiligenceResponse creer(DiligenceRequest req, String email) {
        if (diligenceRepository.existsByReference(req.getReference()))
            throw new IllegalArgumentException("Référence déjà existante : " + req.getReference());
        Utilisateur createur = (Utilisateur) utilisateurService.loadUserByUsername(email);
        Diligence d = Diligence.builder()
            .reference(req.getReference()).titre(req.getTitre()).objet(req.getObjet())
            .typeDiligence(req.getTypeDiligence()).client(req.getClient())
            .autresParties(req.getAutresParties()).situation(req.getSituation())
            .nature(req.getNature()).imputation(req.getImputation())
            .dateDiligence(req.getDateDiligence()).echeance(req.getEcheance())
            .statut(req.getStatut() != null ? req.getStatut() : StatutDiligence.En_attente)
            .createur(createur)
            .versionActuelle(1)
            .build();
        Long litigeId = req.getLitigeId();

        if (litigeId != null) { 
            litigeRepository.findById(litigeId) 
                .ifPresent(d::setLitige);
}
        //@SuppressWarnings("null")
        return toResponse(diligenceRepository.save(d));
    }

    @Transactional
    public DiligenceResponse modifier(Long id, DiligenceRequest req, String email) {
        Diligence d = findEntityById(id);
        d.setTitre(req.getTitre()); d.setObjet(req.getObjet());
        d.setTypeDiligence(req.getTypeDiligence()); d.setClient(req.getClient());
        d.setAutresParties(req.getAutresParties()); d.setSituation(req.getSituation());
        d.setNature(req.getNature()); d.setImputation(req.getImputation());
        d.setDateDiligence(req.getDateDiligence()); d.setEcheance(req.getEcheance());
        if (req.getStatut() != null) d.setStatut(req.getStatut());
        return toResponse(diligenceRepository.save(d));
    }

    @Transactional
    @SuppressWarnings("null")
    public void supprimer(Long id) { diligenceRepository.deleteById(id); }

    // ── Génération .docx ──────────────────────────────────────
    @Transactional
    public DiligenceResponse genererDocumentDansApplication(Long id, String username) throws IOException {

        Diligence d = findEntityById(id);
        Utilisateur user = (Utilisateur) utilisateurService.loadUserByUsername(username);

        Path dossier = Paths.get(uploadDir, "diligences");
        Files.createDirectories(dossier);

        String nomFichier = d.getReference().replaceAll("[^a-zA-Z0-9]", "_")
                + "_" +
                d.getTitre().replaceAll("[^a-zA-Z0-9]", "_")
                + ".docx";

        Path fichier = dossier.resolve(nomFichier);

        Optional<DiligenceTemplateService.TemplateApplique> tmpl =
                (d.getNature() != null)
                        ? templateService.getTemplate(d.getTypeDiligence().name(), d.getNature())
                        : Optional.empty();

        Map<String, String> vars = templateService.buildVariables(
                d.getClient(),
                d.getObjet(),
                d.getSituation(),
                d.getNature(),
                d.getImputation(),
                d.getLitige() != null ? d.getLitige().getReference() : null,
                d.getDateDiligence(),
                d.getCreateur()
        );

        if (tmpl.isPresent()) {
            genererAvecTemplate(d, tmpl.get(), vars, fichier);
        } else {
            genererSimple(d, fichier);
        }

        d.setNomDocument(nomFichier);
        d.setCheminDocument(fichier.toString());

        documentVersionService.enregistrerNouvelleVersion(
                d,
                nomFichier,
                fichier.toString(),
                user,
               "Document généré pour la diligence " + d.getReference(),
                d.getContenuDocument()
        );

        return toResponse(diligenceRepository.save(d));
    }
    @Transactional
    public void uploadNouvelleVersion(
            Long id,
            MultipartFile file,
            String commentaire,
            String email) throws IOException {

       Diligence d = findEntityById(id);
            Utilisateur user = (Utilisateur) utilisateurService.loadUserByUsername(email);

            // 🔥 récupérer version
            int version = documentVersionService.getNextVersionNumber(d);

            // 🔥 nettoyer référence
            String reference = d.getReference().replaceAll("[^a-zA-Z0-9]", "_");

            // 🔥 nouveau nom propre
            String nomFichier = reference + "_v" + version + ".docx";

            // 🔥 dossier
            Path dossier = Paths.get(uploadDir, "diligences", "versions");
            Files.createDirectories(dossier);

            // 🔥 chemin final
            Path chemin = dossier.resolve(nomFichier);

            // 🔥 sauvegarde fichier
            Files.copy(file.getInputStream(), chemin, StandardCopyOption.REPLACE_EXISTING);

            // 🔥 enregistrer version
            documentVersionService.enregistrerNouvelleVersion(
                d,
                nomFichier,
                chemin.toString(),
                user,
                commentaire,
                null 
            );

            // 🔥 mettre à jour le document courant
            d.setNomDocument(nomFichier);
            d.setCheminDocument(chemin.toString());

            diligenceRepository.save(d);
    }
   @Transactional
    public void modifierContenuDocument(Long id, String contenu, String username) {

        Diligence d = findEntityById(id);

        d.setContenuDocument(contenu);

        diligenceRepository.save(d);
    }

    private void genererAvecTemplate(
            Diligence d, DiligenceTemplateService.TemplateApplique tmpl,
            Map<String, String> vars, Path dest) throws IOException {
        try (XWPFDocument doc = new XWPFDocument();
             FileOutputStream out = new FileOutputStream(dest.toFile())) {
             CTSectPr sectPr = doc.getDocument().getBody().addNewSectPr();
             CTPageMar pageMar = sectPr.addNewPgMar();
             pageMar.setTop(BigInteger.valueOf(1440));
             pageMar.setBottom(BigInteger.valueOf(1440));
             pageMar.setLeft(BigInteger.valueOf(1440));
             pageMar.setRight(BigInteger.valueOf(1440));
            centre(doc, "SONATEL — DIRECTION JURIDIQUE ET CONTENTIEUX", true, 12);
            vide(doc);
            centre(doc, templateService.substituer(tmpl.titreDefaut(), vars).toUpperCase(), true, 14);
            vide(doc);
            lv(doc, "Référence",    d.getReference());
            lv(doc, "Date",         d.getDateDiligence().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            if (d.getNature()     != null) lv(doc, "Nature",     d.getNature());
            if (d.getImputation() != null) lv(doc, "Imputation", d.getImputation());
            vide(doc);

            for (DiligenceTemplateService.TemplateSection s : tmpl.sections()) {
                XWPFParagraph pt = doc.createParagraph(); pt.setSpacingBefore(300);
                XWPFRun rt = pt.createRun(); rt.setBold(true); rt.setFontSize(11);
                rt.setUnderline(UnderlinePatterns.SINGLE); rt.setText(s.titre());

                String contenu = templateService.substituer(s.contenu(), vars);
                for (String ligne : contenu.split("\n")) {
                    XWPFParagraph p = doc.createParagraph(); p.setSpacingAfter(60);
                    p.createRun().setText(ligne.isBlank() ? " " : ligne);
                }
            }
            if (d.getContenuDocument() != null && !d.getContenuDocument().isBlank()) {
               String contenuPropre = d.getContenuDocument()
                .replace("</p>", "\n")
                .replace("<br>", "\n")
                .replace("<br/>", "\n")
                .replace("<br />", "\n")
                .replaceAll("<[^>]*>", "")
                .replace("&nbsp;", " ")
                .replace("&#39;", "'")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">");

                vide(doc);
                

                for (String ligne : contenuPropre.split("\n")) {
                    pg(doc, ligne.isBlank() ? " " : ligne);
                }
            }
            doc.write(out);
        }
    }

    private void genererSimple(Diligence d, Path dest) throws IOException {
        System.out.println(" CONTENU DOCUMENT = " + d.getContenuDocument());
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try (XWPFDocument doc = new XWPFDocument();
             FileOutputStream out = new FileOutputStream(dest.toFile())) {
             CTSectPr sectPr = doc.getDocument().getBody().addNewSectPr();
             CTPageMar pageMar = sectPr.addNewPgMar();
             pageMar.setTop(BigInteger.valueOf(1440));
             pageMar.setBottom(BigInteger.valueOf(1440));
             pageMar.setLeft(BigInteger.valueOf(1440));
             pageMar.setRight(BigInteger.valueOf(1440));
            centre(doc, "SONATEL — DIRECTION JURIDIQUE ET CONTENTIEUX", true, 12);
            vide(doc);
            centre(doc, d.getTypeDiligence().name().replace("_"," ").toUpperCase(), true, 14);
            vide(doc);
            lv(doc, "Référence", d.getReference());
            lv(doc, "Date",      d.getDateDiligence().format(fmt));
            if (d.getClient()     != null) lv(doc, "Client",     d.getClient());
            if (d.getNature()     != null) lv(doc, "Nature",     d.getNature());
            if (d.getImputation() != null) lv(doc, "Imputation", d.getImputation());
            vide(doc);
            st(doc, "OBJET"); pg(doc, d.getObjet());
            if (d.getContenuDocument() != null && !d.getContenuDocument().isBlank()) {
              String contenuPropre = d.getContenuDocument()
                .replace("</p>", "\n")
                .replace("<br>", "\n")
                .replace("<br/>", "\n")
                .replace("<br />", "\n")
                .replaceAll("<[^>]*>", "")
                .replace("&nbsp;", " ")
                .replace("&#39;", "'")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">");

                vide(doc);
                

                for (String ligne : contenuPropre.split("\n")) {
                    pg(doc, ligne.isBlank() ? " " : ligne);
                }
            }
            if (d.getSituation() != null) { vide(doc); st(doc, "SITUATION"); pg(doc, d.getSituation()); }
            vide(doc);
            XWPFParagraph sig = doc.createParagraph();
            sig.setAlignment(ParagraphAlignment.RIGHT);
            sig.createRun().setText("Dakar, le " + d.getDateDiligence().format(fmt));
            XWPFParagraph sn = doc.createParagraph();
            sn.setAlignment(ParagraphAlignment.RIGHT);
            XWPFRun rn = sn.createRun(); rn.setBold(true);
            rn.setText(d.getCreateur().getPrenom() + " " + d.getCreateur().getNom());
            doc.write(out);
        }
    }

    // Micro-helpers POI
    private void centre(XWPFDocument doc, String txt, boolean bold, int size) {
        XWPFParagraph p = doc.createParagraph(); p.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun r = p.createRun(); r.setBold(bold); r.setFontSize(size); r.setText(txt);
    }
    private void vide(XWPFDocument doc) { doc.createParagraph().createRun().setText(""); }
    private void lv(XWPFDocument doc, String l, String v) {
        XWPFParagraph p = doc.createParagraph();
        XWPFRun rl = p.createRun(); rl.setBold(true); rl.setText(l + " : ");
        p.createRun().setText(v);
    }
    private void st(XWPFDocument doc, String t) {
        XWPFParagraph p = doc.createParagraph();
        XWPFRun r = p.createRun(); r.setBold(true); r.setFontSize(11);
        r.setUnderline(UnderlinePatterns.SINGLE); r.setText(t);
    }
    private void pg(XWPFDocument doc, String txt) {
    XWPFParagraph p = doc.createParagraph();
    p.setAlignment(ParagraphAlignment.BOTH);
    p.setSpacingAfter(120);

    XWPFRun r = p.createRun();
    r.setFontSize(12);
    r.setText(txt);
}

    @SuppressWarnings("null")
    public Diligence findEntityById(Long id) {
        return diligenceRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Diligence introuvable : " + id));
    }

    private DiligenceResponse toResponse(Diligence d) {
        return DiligenceResponse.builder()
            .id(d.getId()).reference(d.getReference()).titre(d.getTitre()).objet(d.getObjet())
            .typeDiligence(d.getTypeDiligence().name()).client(d.getClient())
            .autresParties(d.getAutresParties()).situation(d.getSituation())
            .nature(d.getNature()).imputation(d.getImputation())
            .dateDiligence(d.getDateDiligence()).echeance(d.getEcheance())
            .dateExecution(d.getDateExecution()).statut(d.getStatut().name())
            .nomDocument(d.getNomDocument()).documentGenere(d.getNomDocument() != null)
            .contenuDocument(d.getContenuDocument())
            .litigeId(d.getLitige() != null ? d.getLitige().getId() : null)
            .litigeReference(d.getLitige() != null ? d.getLitige().getReference() : null)
            .createurNom(d.getCreateur().getNom()).createurPrenom(d.getCreateur().getPrenom())
            .createdAt(d.getCreatedAt()).updatedAt(d.getUpdatedAt())
            .build();
    }
}