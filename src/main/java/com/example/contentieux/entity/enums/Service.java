package com.example.contentieux.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Service {
    PENAL_SOCIAL,
    ADMIN_CIVIL_COMMERCIAL;

    @JsonCreator
    public static Service fromString(String value) {
        if (value == null) return null;
        return Service.valueOf(value.toUpperCase());
    }
}