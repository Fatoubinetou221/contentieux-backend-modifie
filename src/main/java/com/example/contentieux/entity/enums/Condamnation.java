package com.example.contentieux.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Condamnation {
    EN_FAVEUR_SNT,
    EN_DEFAVEUR_SNT;

    @JsonCreator
    public static Condamnation fromString(String value) {
        if (value == null) return null;
        return Condamnation.valueOf(value.toUpperCase());
    }
}