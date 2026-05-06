package com.example.contentieux.controller;

import com.example.contentieux.dto.LoginRequest;
import com.example.contentieux.dto.LoginResponse;
import com.example.contentieux.dto.RegisterRequest;
import com.example.contentieux.entity.Utilisateur;
import com.example.contentieux.security.JwtUtils;
import com.example.contentieux.service.UtilisateurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils              jwtUtils;
    private final UtilisateurService    utilisateurService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getMotDePasse())
        );
        Utilisateur utilisateur = (Utilisateur) auth.getPrincipal();
        String token = jwtUtils.generateToken(utilisateur);

        return ResponseEntity.ok(
            LoginResponse.builder()
                .token(token)
                .type("Bearer")
                .id(utilisateur.getId())
                .nom(utilisateur.getNom())
                .prenom(utilisateur.getPrenom())
                .email(utilisateur.getEmail())
                .role(utilisateur.getRole().name())
                .fonction(utilisateur.getFonction() != null ? utilisateur.getFonction().name() : null)
                .service(utilisateur.getService()  != null ? utilisateur.getService().name()  : null)
                .build()
        );
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        utilisateurService.creer(request);
        return ResponseEntity.ok("Utilisateur créé avec succès");
    }
}