package com.example.contentieux.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Fonction {
    CHEF_DEPARTEMENT,
    CHEF_SERVICE,
    AGENT;

    @JsonCreator
    public static Fonction fromString(String value) {
        if (value == null) return AGENT;
        return Fonction.valueOf(value.toUpperCase());
    }
}