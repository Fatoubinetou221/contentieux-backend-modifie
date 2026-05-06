package com.example.contentieux.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProcedureDTO {

    private String droitApplicable;
    private Boolean litigeAProvisionner;
    private BigDecimal montantProvision;
    private String devise;
}
