package com.example.contentieux.controller;

import com.example.contentieux.dto.UpdateUserRequest;
import com.example.contentieux.entity.Utilisateur;
import com.example.contentieux.entity.enums.Fonction;
import com.example.contentieux.entity.enums.Role;
import com.example.contentieux.entity.enums.Service;
import com.example.contentieux.service.UtilisateurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Utilisateur>> liste() {
        return ResponseEntity.ok(utilisateurService.findAll());
    }

    @GetMapping("/service/{service}")
    @PreAuthorize("hasAnyRole('ADMIN','JURISTE')")
    public ResponseEntity<List<Utilisateur>> listeParService(@PathVariable Service service) {
        return ResponseEntity.ok(utilisateurService.findByService(service));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Utilisateur> findById(@PathVariable Long id) {
        return ResponseEntity.ok(utilisateurService.findById(id));
    }

    // ── Modifier mot de passe / rôle / fonction / service / statut ──
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Utilisateur> modifier(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(utilisateurService.modifier(id, request));
    }

    // ── Modifier les privilèges uniquement ────────────────────
    @PatchMapping("/{id}/privileges")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Utilisateur> modifierPrivileges(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        Role     role     = body.containsKey("role")     ? Role.valueOf(body.get("role").toUpperCase())         : null;
        Fonction fonction = body.containsKey("fonction") ? Fonction.valueOf(body.get("fonction").toUpperCase()) : null;
        return ResponseEntity.ok(utilisateurService.modifierPrivileges(id, role, fonction));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> desactiver(@PathVariable Long id) {
        utilisateurService.desactiver(id);
        return ResponseEntity.noContent().build();
    }
}