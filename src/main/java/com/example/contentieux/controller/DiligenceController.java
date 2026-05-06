package com.example.contentieux.controller;

import com.example.contentieux.dto.DiligenceRequest;
import com.example.contentieux.dto.DiligenceResponse;
import com.example.contentieux.dto.DocumentVersionResponse;
import com.example.contentieux.service.DiligenceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.contentieux.service.DocumentVersionService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/diligences")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class DiligenceController {

    private final DiligenceService diligenceService;
    private final DocumentVersionService documentVersionService;

    // ── Liste selon le rôle ───────────────────────────────────
    @GetMapping
    public ResponseEntity<List<DiligenceResponse>> liste(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(diligenceService.getMesDiligences(userDetails.getUsername()));
    }

    // ── Historique ────────────────────────────────────────────
    @GetMapping("/historique")
    public ResponseEntity<List<DiligenceResponse>> historique(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(diligenceService.getHistorique(userDetails.getUsername()));
    }

    // ── Créer ─────────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<DiligenceResponse> creer(
            @Valid @RequestBody DiligenceRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(diligenceService.creer(request, userDetails.getUsername()));
    }

    // ── Modifier ──────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<DiligenceResponse> modifier(
            @PathVariable Long id,
            @Valid @RequestBody DiligenceRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(diligenceService.modifier(id, request, userDetails.getUsername()));
    }

    // ── Supprimer ─────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        diligenceService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    // ── Générer et télécharger le .docx ───────────────────────
    @PostMapping("/{id}/generer-document")
    public ResponseEntity<DiligenceResponse> genererDocumentDansApplication(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {

        return ResponseEntity.ok(
                diligenceService.genererDocumentDansApplication(id, userDetails.getUsername())
        );
    }
    //contenue document
    @PutMapping("/{id}/contenu-document")
    public ResponseEntity<Void> modifierContenuDocument(
            @PathVariable Long id,
            @RequestBody String contenu,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {

        diligenceService.modifierContenuDocument(id, contenu, userDetails.getUsername());

        return ResponseEntity.ok().build();
    }

    @GetMapping("/versions/{versionId}/download")
        public ResponseEntity<Resource> telechargerVersion(@PathVariable Long versionId) throws IOException {
            return documentVersionService.telechargerVersion(versionId);
    }
    //upload
    @PostMapping("/{id}/upload-version")
        public ResponseEntity<String> uploadNouvelleVersion(
                @PathVariable Long id,
                @RequestParam("file") MultipartFile file,
                @RequestParam(value = "commentaire", required = false) String commentaire,
                @AuthenticationPrincipal UserDetails userDetails) throws IOException {

            diligenceService.uploadNouvelleVersion(
                    id,
                    file,
                    commentaire,
                    userDetails.getUsername()
            );

    return ResponseEntity.ok("Nouvelle version enregistrée avec succès.");
}
  @GetMapping("/{id}/versions")
    public ResponseEntity<List<DocumentVersionResponse>> getHistoriqueVersions(
        @PathVariable Long id) {
    return ResponseEntity.ok(
            documentVersionService.getHistoriqueVersions(id)
    );
}
@GetMapping("/versions/{versionId}/preview-pdf")
public ResponseEntity<Resource> visualiserVersionPdf(@PathVariable Long versionId)
        throws IOException, InterruptedException {
    return documentVersionService.visualiserVersionPdf(versionId);
}
@GetMapping("/versions/{versionId}/contenu")
public ResponseEntity<String> getContenuVersion(@PathVariable Long versionId) {
    return ResponseEntity.ok(documentVersionService.getContenuVersion(versionId));
}
@PutMapping("/versions/{versionId}/restaurer")
public ResponseEntity<Void> restaurerVersion(@PathVariable Long versionId) {
    documentVersionService.restaurerVersion(versionId);
    return ResponseEntity.ok().build();
}
}