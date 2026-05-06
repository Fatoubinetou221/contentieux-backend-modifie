package com.example.contentieux.controller;

import com.example.contentieux.dto.CommentaireRequest;
import com.example.contentieux.dto.CommentaireResponse;
import com.example.contentieux.dto.LitigeRequest;
import com.example.contentieux.dto.LitigeResponse;
import com.example.contentieux.entity.Litige;
import com.example.contentieux.entity.LitigeCommentaire;
import com.example.contentieux.entity.LitigeEvenement;
import com.example.contentieux.entity.enums.PreContentieux;
import com.example.contentieux.entity.enums.Statut;
import com.example.contentieux.mapper.LitigeMapper;
import com.example.contentieux.service.LitigeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/litiges")
@RequiredArgsConstructor
public class LitigeController {

    private final LitigeService litigeService;
    private final LitigeMapper  litigeMapper;

    // ── LISTE filtrée selon le rôle ───────────────────────────
    @GetMapping
    public ResponseEntity<Page<LitigeResponse>> liste(
            @RequestParam(required = false) Statut statut,
            @RequestParam(required = false) PreContentieux preContentieux,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserDetails userDetails) {

        Page<LitigeResponse> result = litigeService
            .rechercher(statut, preContentieux, keyword, page, size, userDetails.getUsername())
            .map(litigeMapper::toResponse);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LitigeResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(litigeMapper.toResponse(litigeService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<LitigeResponse> creer(
            @Valid @RequestBody LitigeRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Litige litige = litigeService.creer(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(litigeMapper.toResponse(litige));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LitigeResponse> modifier(
            @PathVariable Long id,
            @Valid @RequestBody LitigeRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(litigeMapper.toResponse(
            litigeService.modifier(id, request, userDetails.getUsername())
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        litigeService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/commentaires")
    public ResponseEntity<List<CommentaireResponse>> getCommentaires(@PathVariable Long id) {
        return ResponseEntity.ok(
            litigeService.getCommentaires(id).stream()
                .map(c -> CommentaireResponse.builder()
                    .id(c.getId()).contenu(c.getContenu()).createdAt(c.getCreatedAt())
                    .auteurNom(c.getAuteur().getNom()).auteurPrenom(c.getAuteur().getPrenom())
                    .build())
                .collect(Collectors.toList())
        );
    }

    @PostMapping("/{id}/commentaires")
    public ResponseEntity<CommentaireResponse> ajouterCommentaire(
            @PathVariable Long id,
            @Valid @RequestBody CommentaireRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        LitigeCommentaire c = litigeService.ajouterCommentaire(id, request.getContenu(), userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(
            CommentaireResponse.builder()
                .id(c.getId()).contenu(c.getContenu()).createdAt(c.getCreatedAt())
                .auteurNom(c.getAuteur().getNom()).auteurPrenom(c.getAuteur().getPrenom())
                .build()
        );
    }

    @GetMapping("/{id}/historique")
    public ResponseEntity<List<LitigeEvenement>> getHistorique(@PathVariable Long id) {
        return ResponseEntity.ok(litigeService.getEvenements(id));
    }
}