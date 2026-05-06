package com.example.contentieux.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum TypeDiligence {
    Memo_interne,
    Mise_en_demeure,
    Assignation,
    Conclusions,
    Rapport,
    Autre;

    @JsonCreator
    public static TypeDiligence fromString(String v) {
        if (v == null) return Autre;
        for (TypeDiligence t : values()) if (t.name().equalsIgnoreCase(v)) return t;
        return Autre;
    }
}