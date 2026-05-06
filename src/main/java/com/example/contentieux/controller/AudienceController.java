package com.example.contentieux.controller;

import com.example.contentieux.dto.AudienceResponse;
import com.example.contentieux.service.AudienceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audiences")
@RequiredArgsConstructor
public class AudienceController {

    private final AudienceService audienceService;

    // ── Audiences à venir selon le rôle ───────────────────────
    @GetMapping
    public ResponseEntity<List<AudienceResponse>> getMesAudiences(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
            audienceService.getAudiencesPourUtilisateur(userDetails.getUsername())
        );
    }

    // ── Audiences passées ─────────────────────────────────────
    @GetMapping("/historique")
    public ResponseEntity<List<AudienceResponse>> getHistorique(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
            audienceService.getAudiencesPassees(userDetails.getUsername())
        );
    }
}