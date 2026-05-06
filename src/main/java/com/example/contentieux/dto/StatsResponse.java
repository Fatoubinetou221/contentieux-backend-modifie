package com.example.contentieux.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
public class StatsResponse {

    private Long totalLitiges;
    private Long litigesAProvisionner;
    private BigDecimal montantTotalProvision;
    private Long litigesOuvertsMoisActuel;

    private List<StatItem> parStatut;
    private List<StatItem> parResultat;
    private List<StatItem> parPositionOrange;
    private List<StatItem> parExercice;

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    public static class StatItem {
        private String label;
        private Long count;
    }
}
