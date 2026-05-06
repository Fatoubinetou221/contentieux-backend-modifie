package com.example.contentieux.service;

import com.example.contentieux.entity.Litige;
import com.example.contentieux.entity.LitigeFichier;
import com.example.contentieux.entity.Utilisateur;
import com.example.contentieux.entity.enums.CategorieFichier;
import com.example.contentieux.repository.LitigeFichierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FichierService {

    private final LitigeFichierRepository fichierRepository;
    private final LitigeService litigeService;
    private final UtilisateurService utilisateurService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Transactional
    public LitigeFichier upload(Long litigeId, MultipartFile file,
                                CategorieFichier categorie, String email) throws IOException {
        Litige litige = litigeService.findById(litigeId);
        Utilisateur uploader = (Utilisateur) utilisateurService.loadUserByUsername(email);

        Path dossier = Paths.get(uploadDir, "litige_" + litigeId);
        Files.createDirectories(dossier);

        String nomOriginal = file.getOriginalFilename();
        String extension = "";
        if (nomOriginal != null && nomOriginal.contains(".")) {
            extension = nomOriginal.substring(nomOriginal.lastIndexOf("."));
        }
        String nomFichier = UUID.randomUUID() + extension;
        Path destination = dossier.resolve(nomFichier);
        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

        LitigeFichier fichier = LitigeFichier.builder()
            .litige(litige)
            .categorie(categorie != null ? categorie : CategorieFichier.Autre)
            .nomOriginal(nomOriginal)
            .cheminStockage(destination.toString())
            .mimeType(file.getContentType())
            .tailleOctets(file.getSize())
            .uploadePar(uploader)
            .build();

        return fichierRepository.save(fichier);
    }

    public List<LitigeFichier> findByLitige(Long litigeId) {
        return fichierRepository.findByLitigeId(litigeId);
    }

    public Path getPath(Long fichierId) {
        LitigeFichier fichier = fichierRepository.findById(fichierId)
            .orElseThrow(() -> new IllegalArgumentException("Fichier introuvable : " + fichierId));
        return Paths.get(fichier.getCheminStockage());
    }

    @Transactional
    public void supprimer(Long fichierId) throws IOException {
        LitigeFichier fichier = fichierRepository.findById(fichierId)
            .orElseThrow(() -> new IllegalArgumentException("Fichier introuvable : " + fichierId));
        Files.deleteIfExists(Paths.get(fichier.getCheminStockage()));
        fichierRepository.delete(fichier);
    }
}
