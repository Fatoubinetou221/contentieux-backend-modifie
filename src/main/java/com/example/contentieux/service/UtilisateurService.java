package com.example.contentieux.service;

import com.example.contentieux.dto.RegisterRequest;
import com.example.contentieux.dto.UpdateUserRequest;
import com.example.contentieux.entity.Utilisateur;
import com.example.contentieux.entity.enums.Fonction;
import com.example.contentieux.entity.enums.Role;
import com.example.contentieux.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UtilisateurService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder       passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return utilisateurRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable : " + email));
    }

    @Transactional
    public Utilisateur creer(RegisterRequest request) {
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email déjà utilisé : " + request.getEmail());
        }
        Utilisateur utilisateur = Utilisateur.builder()
            .nom(request.getNom())
            .prenom(request.getPrenom())
            .email(request.getEmail())
            .motDePasse(passwordEncoder.encode(request.getMotDePasse()))
            .role(request.getRole() != null ? request.getRole() : Role.JURISTE)
            .service(request.getService())
            .fonction(request.getFonction() != null ? request.getFonction() : Fonction.AGENT)
            .actif(true)
            .build();
        return utilisateurRepository.save(utilisateur);
    }

    // ── Modifier mot de passe / rôle / fonction / service / statut ──
    @Transactional
    public Utilisateur modifier(Long id, UpdateUserRequest request) {
        Utilisateur utilisateur = findById(id);
        if (request.getMotDePasse() != null && !request.getMotDePasse().isBlank()) {
            utilisateur.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));
        }
        if (request.getRole()     != null) utilisateur.setRole(request.getRole());
        if (request.getFonction() != null) utilisateur.setFonction(request.getFonction());
        if (request.getService()  != null) utilisateur.setService(request.getService());
        if (request.getActif()    != null) utilisateur.setActif(request.getActif());
        return utilisateurRepository.save(utilisateur);
    }

    @Transactional
    public Utilisateur modifierPrivileges(Long id, Role role, Fonction fonction) {
        Utilisateur utilisateur = findById(id);
        if (role     != null) utilisateur.setRole(role);
        if (fonction != null) utilisateur.setFonction(fonction);
        return utilisateurRepository.save(utilisateur);
    }

    public List<Utilisateur> findAll() {
        return utilisateurRepository.findAll();
    }

    public List<Utilisateur> findByService(com.example.contentieux.entity.enums.Service service) {
        return utilisateurRepository.findByService(service);
    }

    public Utilisateur findById(Long id) {
        return utilisateurRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable : " + id));
    }

    @Transactional
    public void desactiver(Long id) {
        Utilisateur utilisateur = findById(id);
        utilisateur.setActif(false);
        utilisateurRepository.save(utilisateur);
    }
}