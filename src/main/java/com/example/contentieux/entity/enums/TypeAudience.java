package com.example.contentieux.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum TypeAudience {
    Audience_mise_en_etat,
    Audience_plaidoirie,
    Audience_jugement,
    Audience_conciliation,
    Refere;

    @JsonCreator
    public static TypeAudience fromString(String value) {
        if (value == null) return null;
        return TypeAudience.valueOf(value);
    }
}