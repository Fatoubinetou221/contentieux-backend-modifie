package com.example.contentieux.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Role {
    ADMIN,
    JURISTE,
    LECTEUR;

    @JsonCreator
    public static Role fromString(String value) {
        if (value == null) return null;
        return Role.valueOf(value.toUpperCase());
    }
}