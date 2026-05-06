package com.example.contentieux.controller;

import com.example.contentieux.entity.LitigeFichier;
import com.example.contentieux.entity.enums.CategorieFichier;
import com.example.contentieux.service.FichierService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/litiges/{litigeId}/fichiers")
@RequiredArgsConstructor
public class FichierController {

    private final FichierService fichierService;

    @GetMapping
    public ResponseEntity<List<LitigeFichier>> liste(@PathVariable Long litigeId) {
        return ResponseEntity.ok(fichierService.findByLitige(litigeId));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<LitigeFichier> upload(
            @PathVariable Long litigeId,
            @RequestPart("file") MultipartFile file,
            @RequestParam(required = false) CategorieFichier categorie,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        LitigeFichier fichier = fichierService.upload(litigeId, file, categorie, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(fichier);
    }

    @GetMapping("/{fichierId}/download")
    public ResponseEntity<Resource> download(
            @PathVariable Long litigeId,
            @PathVariable Long fichierId) throws IOException {
        Path path = fichierService.getPath(fichierId);
        Resource resource = new UrlResource(path.toUri());
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + path.getFileName() + "\"")
            .body(resource);
    }

    @DeleteMapping("/{fichierId}")
    public ResponseEntity<Void> supprimer(
            @PathVariable Long litigeId,
            @PathVariable Long fichierId) throws IOException {
        fichierService.supprimer(fichierId);
        return ResponseEntity.noContent().build();
    }
}
