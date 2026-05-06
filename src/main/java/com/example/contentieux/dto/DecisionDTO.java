package com.example.contentieux.dto;

import com.example.contentieux.entity.enums.DecisionDefinitive;
import com.example.contentieux.entity.enums.ResultatDecision;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class DecisionDTO {

    private ResultatDecision resultatDecision;
    private DecisionDefinitive decisionDefinitive;
    private String resumeDecision;
    private LocalDate dateDecision;
}
