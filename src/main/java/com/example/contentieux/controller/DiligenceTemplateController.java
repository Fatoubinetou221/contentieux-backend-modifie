package com.example.contentieux.controller;

import com.example.contentieux.service.DiligenceTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/diligences/templates")
@RequiredArgsConstructor
public class DiligenceTemplateController {

    private final DiligenceTemplateService templateService;

    // ── Tous les templates ────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<Map<String, String>>> tous() {
        return ResponseEntity.ok(templateService.getTousTemplates());
    }

    // ── Natures disponibles pour un type ─────────────────────
    @GetMapping("/natures/{type}")
    public ResponseEntity<List<String>> natures(@PathVariable String type) {
        return ResponseEntity.ok(templateService.getNaturesParType(type));
    }

    // ── Auto-complétion : type + nature → template ────────────
    @GetMapping("/auto")
    public ResponseEntity<?> autoComplete(
            @RequestParam String type,
            @RequestParam String nature) {

        Optional<DiligenceTemplateService.TemplateApplique> template =
            templateService.getTemplate(type, nature);

        if (template.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(template.get());
    }
}