package com.example.contentieux.service;

import com.example.contentieux.dto.DocumentVersionResponse;
import com.example.contentieux.entity.Diligence;
import com.example.contentieux.entity.DocumentVersion;
import com.example.contentieux.entity.Utilisateur;
import com.example.contentieux.repository.DocumentVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DocumentVersionService {

    private final DocumentVersionRepository documentVersionRepository;

    public Path convertirEnPdf(Path docxPath) throws IOException, InterruptedException {
        Path pdfDir = docxPath.getParent().resolve("pdf");
        Files.createDirectories(pdfDir);

        String sofficePath = "C:\\Program Files\\LibreOffice\\program\\soffice.exe";

        ProcessBuilder pb = new ProcessBuilder(
                sofficePath,
                "--headless",
                "--convert-to", "pdf",
                "--outdir", pdfDir.toString(),
                docxPath.toString()
        );

        Process process = pb.start();
        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new RuntimeException("Erreur conversion PDF");
        }

        String pdfName = docxPath.getFileName().toString()
                .replace(".docx", ".pdf");

        return pdfDir.resolve(pdfName);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> visualiserVersionPdf(Long versionId)
            throws IOException, InterruptedException {

        DocumentVersion version = documentVersionRepository.findById(versionId)
                .orElseThrow(() -> new RuntimeException("Version introuvable"));

        Path docxPath = Paths.get(version.getCheminFichier());
        Path pdfPath = convertirEnPdf(docxPath);

        Resource resource = new UrlResource(pdfPath.toUri());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }

        public DocumentVersion enregistrerNouvelleVersion(
                Diligence diligence,
                String nomFichier,
                String cheminFichier,
                Utilisateur utilisateur,
                String commentaire,
                String contenu) {

        int prochaineVersion = getNextVersionNumber(diligence);

        DocumentVersion version = DocumentVersion.builder()
                .diligence(diligence)
                .versionNumber(prochaineVersion)
                .nomFichier(nomFichier)
                .cheminFichier(cheminFichier)
                .modifiePar(utilisateur)
                .commentaire(commentaire)
                .contenuSnapshot(contenu)
                .build();

        return documentVersionRepository.save(version);
    }
    @Transactional
    public void restaurerVersion(Long versionId) {
        DocumentVersion version = documentVersionRepository.findById(versionId)
                .orElseThrow(() -> new RuntimeException("Version introuvable"));

        Diligence diligence = version.getDiligence();

        diligence.setNomDocument(version.getNomFichier());
        diligence.setCheminDocument(version.getCheminFichier());

        if (version.getContenuSnapshot() != null) {
                diligence.setContenuDocument(version.getContenuSnapshot());
        }
 }
    @Transactional(readOnly = true)
    public List<DocumentVersionResponse> getHistoriqueVersions(Long diligenceId) {
        return documentVersionRepository
                .findByDiligenceIdOrderByVersionNumberDesc(diligenceId)
                .stream()
                .map(version -> DocumentVersionResponse.builder()
                        .id(version.getId())
                        .versionNumber(version.getVersionNumber())
                        .nomFichier(version.getNomFichier())
                        .commentaire(version.getCommentaire())
                        .modifiePar(
                                version.getModifiePar().getPrenom() + " " +
                                version.getModifiePar().getNom()
                        )
                        .dateModification(version.getDateModification())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> telechargerVersion(Long versionId) throws IOException {
        DocumentVersion version = documentVersionRepository.findById(versionId)
                .orElseThrow(() -> new RuntimeException("Version introuvable"));

        Path path = Paths.get(version.getCheminFichier());
        Resource resource = new UrlResource(path.toUri());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + version.getNomFichier() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    public int getNextVersionNumber(Diligence diligence) {
        return documentVersionRepository
                .findTopByDiligenceOrderByVersionNumberDesc(diligence)
                .map(v -> v.getVersionNumber() + 1)
                .orElse(1);
    }
    public String getContenuVersion(Long versionId) {
    DocumentVersion version = documentVersionRepository.findById(versionId)
        .orElseThrow(() -> new RuntimeException("Version introuvable"));

    return version.getContenuSnapshot() != null
        ? version.getContenuSnapshot()
        : "";
}
}