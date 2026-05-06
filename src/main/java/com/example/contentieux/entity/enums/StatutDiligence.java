package com.example.contentieux.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum StatutDiligence {
    En_attente,
    En_cours,
    Termine,
    Annule;

    @JsonCreator
    public static StatutDiligence fromString(String v) {
        if (v == null) return En_attente;
        for (StatutDiligence s : values()) if (s.name().equalsIgnoreCase(v)) return s;
        return En_attente;
    }
}